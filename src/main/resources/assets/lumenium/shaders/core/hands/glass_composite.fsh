#version 150
uniform sampler2D Sampler0;   // hands + held items (alpha = coverage mask)
uniform sampler2D Sampler1;   // blurred scene behind the hands (Kawase)
uniform sampler2D Sampler2;   // sharp scene behind the hands
uniform float time;
uniform vec3 tintColor;
uniform float tintIntensity;
uniform float saturation;
uniform float edgeSoftness;
uniform float texelW;
uniform float texelH;
uniform int ice;
uniform float iceIntensity;
uniform float frostScale;
uniform int fire;
uniform float fireStrength;
uniform float fireRadius;
uniform float fireSpeed;
uniform float fireHeight;
uniform float fireTrail;
uniform int fireBurn;
uniform vec3 fireColor;
uniform float fireColorMix;
uniform int outline;
uniform float glowStrength;
uniform vec3 glowColor;
uniform int shimmer;
uniform float shimmerWidth;
uniform float shimmerPeriod;
in vec2 TexCoord;
out vec4 OutColor;

float hash(vec2 p) {
    return fract(sin(dot(p, vec2(127.1, 311.7))) * 43758.5453);
}

float noise(vec2 p) {
    vec2 i = floor(p);
    vec2 f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    return mix(mix(hash(i), hash(i + vec2(1.0, 0.0)), f.x), mix(hash(i + vec2(0.0, 1.0)), hash(i + vec2(1.0, 1.0)), f.x), f.y);
}

void main() {
    vec4 hand = texture(Sampler0, TexCoord);
    float mask = hand.a;

    // Edge softness: melt the glass silhouette (rounded, "molten" corners).
    if (edgeSoftness > 0.5) {
        float r = edgeSoftness * 0.25;
        float soft = 0.0;
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                soft += texture(Sampler0, TexCoord + vec2(float(i - 1) * r * texelW, float(j - 1) * r * texelH)).a;
            }
        }
        mask = soft / 9.0;
    }

    // Fire field (also outside the mask - flames rise ABOVE the hands).
    float flame = 0.0;
    float smoke = 0.0;
    if (fire == 1) {
        float below = 0.0;
        below += texture(Sampler0, TexCoord + vec2(0.0, texelH * 2.0)).a * 0.60;
        below += texture(Sampler0, TexCoord + vec2(0.0, texelH * (2.0 + fireRadius * 0.15))).a * 0.40;
        below += texture(Sampler0, TexCoord + vec2(0.0, texelH * (2.0 + fireRadius * 0.35))).a * 0.25;
        below = clamp(below, 0.0, 1.0);
        float flick = noise(vec2(TexCoord.x * 24.0, time * fireSpeed * 1.5));
        float rise = noise(vec2(TexCoord.x * 40.0, time * fireSpeed * 3.0 - TexCoord.y * 18.0));
        flame = below * (0.45 + 0.55 * flick) * (0.6 + 0.4 * rise);
        float smokeZone = texture(Sampler0, TexCoord + vec2(0.0, texelH * (2.0 + fireRadius * 0.5))).a;
        float smokeH = clamp(fireHeight / 56.0, 0.0, 1.0);
        smoke = smokeZone * fireTrail * 0.35 * smokeH
            * (0.4 + 0.6 * noise(vec2(TexCoord.x * 14.0, time * fireSpeed - TexCoord.y * 6.0)));
        if (fireBurn == 1 && mask > 0.003) {
            mask *= 1.0 - clamp(flame * 0.85, 0.0, 0.8);
        }
    }

    vec3 outRGB = vec3(0.0);
    float outA = 0.0;

    if (mask > 0.003) {
        vec2 uv = TexCoord;
        if (ice == 1) {
            float freq = mix(60.0, 6.0, clamp(frostScale / 80.0, 0.0, 1.0));
            vec2 off = vec2(noise(TexCoord * freq) - 0.5, noise(TexCoord * freq + vec2(31.7, 17.3)) - 0.5);
            uv += off * iceIntensity * 0.1;
        }

        vec3 blurred = texture(Sampler1, uv).rgb;
        vec3 sharp = texture(Sampler2, uv).rgb;
        vec3 glass = mix(sharp, blurred, 0.72);
        float lum = dot(glass, vec3(0.299, 0.587, 0.114));
        glass = mix(vec3(lum), glass, 1.0 + saturation);
        glass = mix(glass, tintColor, tintIntensity);

        // subtle moving reflection streak across the glass
        float streak = smoothstep(0.02, 0.0, abs(fract((TexCoord.x + TexCoord.y) * 0.5 - time * 0.05) - 0.5) - 0.18);
        glass += vec3(0.10) * streak;

        float edge = 0.0;
        edge += abs(texture(Sampler0, TexCoord + vec2(texelW, 0.0)).a - mask);
        edge += abs(texture(Sampler0, TexCoord - vec2(texelW, 0.0)).a - mask);
        edge += abs(texture(Sampler0, TexCoord + vec2(0.0, texelH)).a - mask);
        edge += abs(texture(Sampler0, TexCoord - vec2(0.0, texelH)).a - mask);
        edge = clamp(edge * 2.0, 0.0, 1.0);

        if (outline == 1) {
            glass += glowColor * edge * glowStrength;
            if (shimmer == 1) {
                float band = 0.5 + 0.5 * sin(TexCoord.x * 300.0 - time * 6.2831853 / shimmerPeriod);
                float sh = smoothstep(1.0 - shimmerWidth * 6.0, 1.0, band);
                glass += vec3(0.9) * sh * edge * glowStrength;
            }
        }

        outRGB = glass;
        outA = mask;
    }

    if (fire == 1) {
        vec3 fireBase = mix(max(hand.rgb, vec3(0.35, 0.12, 0.02)), fireColor, fireColorMix);
        vec3 flameCol = fireBase * fireStrength * 1.4;
        outRGB += flameCol * flame + vec3(0.5) * smoke * 0.6;
        outA = clamp(max(outA, clamp(flame * 1.2, 0.0, 1.0)), 0.0, 1.0);
    }

    if (outA < 0.004) discard;
    OutColor = vec4(outRGB, outA);
}
