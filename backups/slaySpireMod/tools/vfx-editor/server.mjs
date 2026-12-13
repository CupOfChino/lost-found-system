import http from 'node:http';
import path from 'node:path';
import { fileURLToPath, pathToFileURL } from 'node:url';
import { readFile, writeFile, mkdir, mkdtemp, unlink, rmdir } from 'node:fs/promises';
import { createHash } from 'node:crypto';
import { spawn } from 'node:child_process';
import { assets, parameters } from './model.mjs';

const here = path.dirname(fileURLToPath(import.meta.url));
const defaultRoot = path.resolve(here, '../..');
const publicFiles = { '/':'index.html', '/style.css':'style.css', '/app.mjs':'app.mjs', '/draw.mjs':'draw.mjs', '/model.mjs':'model.mjs', '/furioso.mjs':'furioso.mjs', '/mook.mjs':'mook.mjs' };
const mime = { '.html':'text/html; charset=utf-8', '.mjs':'text/javascript; charset=utf-8', '.css':'text/css; charset=utf-8', '.png':'image/png' };
const digest = bytes => createHash('sha256').update(bytes).digest('hex');

function fault(status, message) { return Object.assign(new Error(message), {status}); }

function valuesOf(source) {
  const values = {};
  for (const [key, [,min,max,,fallback]] of Object.entries(parameters)) {
    const match = source.match(new RegExp('^\\s*' + key + '\\s*[:=]\\s*(.*?)\\s*$', 'm'));
    const value = match ? Number(match[1]) : fallback;
    if (!Number.isFinite(value) || value < min || value > max || (key==='deathWidth' && !Number.isInteger(value))) throw fault(422,'游戏配置值无效：'+key);
    values[key] = value;
  }
  return values;
}

async function body(req) {
  const chunks = []; let length = 0;
  for await (const chunk of req) {
    length += chunk.length;
    if (length>8192) throw fault(413,'请求过大');
    chunks.push(chunk);
  }
  try { return JSON.parse(Buffer.concat(chunks).toString()); } catch { throw fault(400,'无效的参数文件'); }
}

export function createEditor({projectRoot=defaultRoot, tempDir=process.env.SLAY_VFX_TEMP || path.join(projectRoot, 'temp')}={}) {
  const res = path.join(projectRoot,'src/main/resources');
  const config = path.join(res,'effects/combat-cues.properties');
  const furiosoDir = path.join(res,'img/effects_Roland/Furioso');
  let busy = false;
  async function save(request) {
    if (busy) throw fault(409,'另一个窗口正在保存，请重新读取');
    busy = true;
    try {
      const old = await readFile(config);
      if (request?.revision !== digest(old)) throw fault(409,'配置已被其他窗口或程序修改，请重新读取后再保存');
      const source = old.toString('utf8');
      let next = source;
      const eol = source.includes('\r\n') ? '\r\n' : '\n';
      for (const [key,[,min,max]] of Object.entries(parameters)) {
        const value = request.values?.[key];
        if (!Number.isFinite(value) || value<min || value>max || (key==='deathWidth' && !Number.isInteger(value))) throw fault(422,'参数超出范围：'+key);
        // 保留注释、其他配置、原文件的换行和未改动数值的格式。
        const item = new RegExp('^([\\t \\uFEFF]*'+key+'[\\t ]*[:=][\\t ]*)([^\\r\\n]*)','m');
        if (item.test(next)) {
          next = next.replace(item,(whole,prefix,prior)=>Number(prior)===value ? whole : prefix+value);
        } else {
          if (next && !next.endsWith('\n')) next+=eol;
          next+=key+'='+value+eol;
        }
      }
      if (source!==next) {
        await mkdir(tempDir,{recursive:true});
        const folder = await mkdtemp(path.join(tempDir,'slay-vfx-save-'));
        const backup = path.join(folder,'combat-cues.properties');
        await writeFile(backup,old,{flag:'wx'});
        try {
          await writeFile(config,next,'utf8');
          if ((await readFile(config,'utf8'))!==next) throw new Error('回读校验失败');
        } catch (error) {
          try { await writeFile(config,await readFile(backup)); } catch {}
          throw fault(500,'保存失败，原配置的备份位于 '+backup+'。'+error.message);
        }
        await unlink(backup);
        await rmdir(folder);
      }
      return {values:valuesOf(next), revision:digest(next)};
    } finally { busy=false; }
  }

  return http.createServer(async(req,reply)=>{
    const send=(status,type,data)=>{ reply.writeHead(status,{'Content-Type':type,'Cache-Control':'no-store'});reply.end(data); };
    const json=(status,data)=>send(status,'application/json; charset=utf-8',JSON.stringify(data));
    try {
      const address='127.0.0.1:'+req.socket.localPort;
      if (req.headers.host!==address) throw fault(403,'请使用编辑器给出的本机地址');
      const url=new URL(req.url,'http://'+address);
      if (url.pathname==='/api/config' && req.method==='PUT') {
        if ((req.headers.origin && req.headers.origin!=='http://'+address) || req.headers['content-type']!=='application/json') throw fault(403,'只接受本机编辑器的保存请求');
        return json(200,await save(await body(req)));
      }
      if (req.method!=='GET') throw fault(405,'不支持的操作');
      if (url.pathname==='/api/ready-mask') return send(200,'application/octet-stream',await readFile(path.join(furiosoDir,'ready-mask.frames')));
      if (url.pathname==='/api/furioso') return send(200,'application/json; charset=utf-8',await readFile(path.join(furiosoDir,'timeline.json')));
      const sheet=url.pathname.match(/^\/asset\/furioso-attack\/(\d+)$/);
      if(sheet){
        const board=JSON.parse(await readFile(path.join(furiosoDir,'timeline.json'),'utf8'));
        const file=board.attackSheets?.[Number(sheet[1])];
        if(typeof file!=='string'||!/^[^/\\:]+\.png$/i.test(file))throw fault(404,'未找到动作图集');
        return send(200,'image/png',await readFile(path.join(furiosoDir,file)));
      }
      if (url.pathname==='/api/config') {
        const bytes=await readFile(config);
        return json(200,{values:valuesOf(bytes.toString('utf8')),revision:digest(bytes)});
      }
      const name=url.pathname.slice('/asset/'.length);
      const file = Object.hasOwn(publicFiles,url.pathname) ? path.join(here,publicFiles[url.pathname]) :
        url.pathname.startsWith('/asset/') && Object.hasOwn(assets,name) ? path.join(res,'img',assets[name]) : null;
      if (!file) throw fault(404,'未找到资源');
      return send(200,mime[path.extname(file)],await readFile(file));
    } catch (error) { json(error.status || (error.code==='ENOENT'?404:500), {error:error.message}); }
  });
}

if (process.argv[1] && pathToFileURL(path.resolve(process.argv[1])).href===import.meta.url) {
  const port=Number(process.env.SLAY_VFX_PORT || 48731);
  const server=createEditor();
  server.on('error',error=>{ console.error(error.code==='EADDRINUSE'?'编辑器端口已在使用。可检查已打开的编辑器，或设置 SLAY_VFX_PORT 更换端口。':error.message);process.exitCode=1; });
  server.listen(port,'127.0.0.1',()=>{
    const url='http://127.0.0.1:'+server.address().port+'/';
    console.log('特效编辑器  '+url+'  （Ctrl+C 关闭）');
    if (process.platform==='win32' && !process.argv.includes('--no-open')) {
      const browser=spawn('rundll32.exe',['url.dll,FileProtocolHandler',url],{windowsHide:true,detached:true,stdio:'ignore'});
      browser.on('error',()=>console.error('请在浏览器打开上方地址')); browser.unref();
    }
  });
}
