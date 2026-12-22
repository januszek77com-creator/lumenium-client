#version 150

// Custom Rain - mokra ziemia + kałuże z falami.
float cr_hash(vec2 p) {
    p = fract(p * vec2(123.34, 456.21));
    p += dot(p, p + 45.32);
    return fract(p.x * p.y);
}

float cr_noise(vec2 p) {
    vec2 i = floor(p);
    vec2 f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    float a = cr_hash(i);
    float b = cr_hash(i + vec2(1.0, 0.0));
    float c = cr_hash(i + vec2(0.0, 1.0));
    float d = cr_hash(i + vec2(1.0, 1.0));
    return mix(mix(a, b, f.x), mix(c, d, f.x), f.y);
}

float cr_fbm(vec2 p) {
    float v = 0.0;
    float a = 0.5;
    for (int i = 0; i < 4; i++) {
        v += a * cr_noise(p);
        p *= 2.03;
        a *= 0.5;
    }
    return v;
}

// koła na wodzie od padających kropli
float cr_ripples(vec2 p, float t) {
    vec2 sp = p * 3.0;
    vec2 id = floor(sp);
    vec2 f = fract(sp) - 0.5;
    float h = cr_hash(id);
    float phase = fract(t * 0.9 + h);
    vec2 center = (vec2(cr_hash(id + 7.1), cr_hash(id + 3.3)) - 0.5) * 0.5;
    float d = length(f - center);
    float ring = smoothstep(0.035, 0.0, abs(d - phase * 0.45));
    return ring * (1.0 - phase);
}

// params: x = mokrość 0..1, y = czas, z = ilość kałuż, w = skala kałuż
vec3 cr_apply(vec3 color, vec3 worldPos, vec3 normal, vec4 params) {
    float wet = params.x;
    if (wet <= 0.001) return color;

    float up = smoothstep(0.7, 0.95, normal.y);

    // wszystko ciemniejsze i bardziej nasycone, gdy mokre
    vec3 c = color * mix(1.0, 0.74, wet);

    // kałuże tylko na poziomych powierzchniach
    float n = cr_fbm(worldPos.xz * params.w);
    float threshold = 1.0 - params.z;
    float puddle = smoothstep(threshold - 0.06, threshold + 0.06, n) * up * wet;

    // dno kałuży ciemne + chłodne odbicie nieba
    vec3 sky = vec3(0.50, 0.62, 0.78);
    vec3 deep = c * 0.50 + vec3(0.02, 0.04, 0.07);
    c = mix(c, deep, puddle);
    c = mix(c, c + sky * 0.22, puddle);

    // fale od kropli
    float rip = cr_ripples(worldPos.xz, params.y);
    c += vec3(0.75, 0.85, 1.0) * rip * 0.35 * puddle;

    return c;
}
