#version 150

uniform sampler2D Sampler0; // silhouette mask
uniform sampler2D Sampler1; // blurred mask (glow)
uniform vec4 GlowColor;
uniform vec4 Params;        // x = strength, y = halo exponent, zw = texel size
uniform vec4 Neon;          // w = fill

in vec2 TexCoord;
out vec4 OutColor;

void main() {
    vec2 uv = TexCoord;
    float mask = texture(Sampler0, uv).r;
    float glow = texture(Sampler1, uv).r;
    vec2 texel = Params.zw;

    // Performance: nothing is drawn where both the mask and its blur are empty,
    // so skip the 57 texture taps for the vast majority of screen pixels.
    if (max(mask, glow) < 0.003) {
        discard;
    }

    // Reject isolated one-pixel hits in the mask before they turn into bright dots after the blur.
    float localCoverage = 0.0;
    for (int x = -1; x <= 1; x++) {
        for (int y = -1; y <= 1; y++) {
            localCoverage += texture(Sampler0, uv + vec2(float(x), float(y)) * texel).r;
        }
    }
    float connected = smoothstep(1.25, 2.5, localCoverage);
    float exterior = max(glow - mask * 0.92, 0.0);
    float halo = pow(smoothstep(0.025, 0.22, exterior), max(Params.y, 0.05));
    float edge = 0.0;
    float nearMask = 0.0;
    for (int x = -3; x <= 3; x++) {
        for (int y = -3; y <= 3; y++) {
            if (x == 0 && y == 0) continue;
            float neighbor = texture(Sampler0, uv + vec2(float(x), float(y)) * texel).r;
            edge = max(edge, neighbor - mask);
            nearMask = max(nearMask, neighbor);
        }
    }
    // A tight dilation hugs the silhouette before the wider Kawase glow begins.
    float tightHalo = smoothstep(0.0, 0.75, nearMask - mask) * connected;
    halo = max(halo, tightHalo * 0.88);
    float outline = smoothstep(0.01, 0.30, edge) * connected;

    // Silhouette fill keeps its own opacity: strength only drives glow and outline.
    float fill = mask * (0.18 + Neon.w * 0.82);
    float alpha = max(max(halo, outline) * Params.x, fill) * GlowColor.a;
    if (alpha <= 0.001) {
        discard;
    }
    vec3 finalColor = GlowColor.rgb * (1.0 + outline * 1.35);
    // premultiplied output (blend: ONE, ONE_MINUS_SRC_ALPHA)
    OutColor = vec4(finalColor * alpha, alpha);
}
