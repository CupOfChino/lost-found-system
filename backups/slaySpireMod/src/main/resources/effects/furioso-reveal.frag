#ifdef GL_ES
precision mediump float;
#endif
uniform sampler2D u_texture;
uniform vec2 u_size;
uniform vec2 u_pivot;
uniform vec4 u_stroke;
uniform float u_progress;
varying vec4 v_color;
varying vec2 v_uv;
void main() {
    vec2 delta = v_uv * u_size - u_pivot;
    float angle = radians(u_stroke.y);
    vec2 axis = vec2(cos(angle), sin(angle));
    float along;
    if (u_stroke.x < 0.5) {
        along = dot(delta, axis) / u_stroke.w;
    } else if (u_stroke.x < 1.5) {
        float turn = atan(axis.x * delta.y - axis.y * delta.x, dot(axis, delta)) * sign(u_stroke.z);
        along = mod(turn + 6.2831853, 6.2831853) / radians(abs(u_stroke.z));
    } else {
        along = length(delta) / u_stroke.w;
    }
    along = clamp(along, 0.0, 1.0);
    float u = min(1.0, u_progress / 0.28);
    float head = 1.0 - (1.0 - u) * (1.0 - u);
    float swept = 1.0 - smoothstep(head - 0.035, head + 0.035, along);
    if (u_progress >= 0.28) swept = 1.0;
    float envelope = smoothstep(0.0, 0.065, u_progress);
    vec4 ink = texture2D(u_texture, v_uv) * v_color;
    gl_FragColor = vec4(ink.rgb, ink.a * swept * envelope);
}
