#version 150
uniform sampler2D Sampler0;
uniform vec3 color;
uniform float fillAlpha;
uniform float time;
in vec2 TexCoord;
out vec4 OutColor;
/* Task 75 "Silk" - procedural silky drape (aurora-silk reference):
 * the WHITE specular ridges are always pure white (never tinted),
 * only the purple body/shadows take the theme color. */
void main() {
    vec4 source = texture(Sampler0, TexCoord);
    if (source.a < 0.01) discard;
    float t = time;
    vec2 uv = TexCoord;
    /* three layered silk folds warped by slow vertical waves */
    float w1 = sin(uv.x * 8.0 + sin(uv.y * 2.0 + t * 0.5) * 1.7 + t * 0.15) * 0.5 + 0.5;
    float w2 = sin(uv.x * 15.0 + sin(uv.y * 3.1 - t * 0.35) * 2.4 - t * 0.22) * 0.5 + 0.5;
    float w3 = sin(uv.x * 3.5 - sin(uv.y * 1.6 + t * 0.25) * 3.2 + t * 0.08) * 0.5 + 0.5;
    float folds = w1 * 0.45 + w2 * 0.30 + w3 * 0.25;
    /* vertical sheen: the drape glows brighter toward the bottom */
    float sheen = mix(0.6, 1.2, 1.0 - uv.y);
    float body = clamp((folds * 0.75 + 0.30) * sheen, 0.0, 1.0);
    /* sharp bright ridges -> FIXED WHITE specular, theme-independent */
    float ridge = pow(clamp(folds, 0.0, 1.0), 2.0);
    float spec = smoothstep(0.55, 0.95, ridge * (0.8 + 0.4 * sheen) + body * 0.15);
    vec3 base = mix(color * 0.18, color, body);
    vec3 silk = mix(base, vec3(1.0), spec);
    OutColor = vec4(mix(source.rgb, silk, fillAlpha), source.a);
}
