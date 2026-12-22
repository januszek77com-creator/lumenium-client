#version 150

#moj_import <minecraft:fog.glsl>

uniform sampler2D Sampler0;

uniform vec4 ColorModulator;
uniform float FogStart;
uniform float FogEnd;
uniform vec4 FogColor;

uniform float uOpacity;
uniform float uFresnelPower;
uniform float uSparkle;
uniform float uTime;
uniform vec4 uTint;

in float vertexDistance;
in vec4 vertexColor;
in vec4 overlayColor;
in vec4 lightMapColor;
in vec2 texCoord0;
in vec3 viewPos;
in vec3 viewNormal;

out vec4 fragColor;

void main() {
    vec4 color = texture(Sampler0, texCoord0);
    if (color.a < 0.05) {
        discard;
    }

    vec3 N = normalize(viewNormal);
    vec3 V = normalize(-viewPos);
    float ndv = clamp(abs(dot(N, V)), 0.0, 1.0);
    float fresnel = pow(1.0 - ndv, max(0.05, uFresnelPower));

    // szklo: przezroczysty srodek, rozjasnione krawedzie
    float alpha = mix(uOpacity, min(1.0, uOpacity + 0.55), fresnel);

    // material szklany: lekko przyciemniony, z zabarwieniem i polyskiem
    vec3 glass = color.rgb * (0.55 + 0.45 * ndv);
    glass = mix(glass, uTint.rgb, uTint.a * 0.30);
    glass = mix(glass, vec3(1.0), fresnel * 0.60);

    // iskra: ruchome ognisko specular
    if (uSparkle > 0.5) {
        vec3 L = normalize(vec3(0.35, 0.9, 0.2));
        vec3 H = normalize(L + V);
        float spec = pow(max(dot(N, H), 0.0), 48.0);
        float twinkle = 0.55 + 0.45 * sin(uTime * 2.7 + viewPos.x * 3.1 + viewPos.y * 2.3);
        glass += vec3(spec * twinkle * 0.9);
    }

    glass *= mix(vec3(1.0), lightMapColor.rgb, 0.60) * vertexColor.rgb * ColorModulator;
    glass = mix(overlayColor.rgb, glass, overlayColor.a);

    fragColor = linear_fog(vec4(glass, alpha), vertexDistance, FogStart, FogEnd, FogColor);
}
