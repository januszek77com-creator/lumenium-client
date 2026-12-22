#version 150

// Mirror = satynowa tkanina 1:1 ze zdjecia referencyjnego (miekkie, pionowe faldy,
// ciemne doliny -> korpus -> jasne polyski).
//
// Wzor faldow to dokladna mapa jasnosci tego zdjecia (textures/hands/silk_drape.png,
// kanal R = jasnosc 0..1), ulozona na ekranie tak, ze rece/przedmiot pokazuja
// fragment obrazka. Kolor liczy sie z DOPASOWANEJ do zdjecia krzywej:
//   kolor = mix(THEME * s(n), BIEL, w(n))
//   - THEME (uniform "multiplier") = fiolet z motywu: zmienia sie razem z Theme
//   - BIEL jest stala (vec3(1.0)) i NIGDY nie zalezy od motywu - to ona daje jasne polyski
//   - dla koloru ok. #8A82FF wynik odtwarza zdjecie z bledem ok. 1%
// Brak petli, 2 samplowania, bez samplowania sceny - lekki dla GPU telefonow (GLES/gl4es/Zink).
// Trail / Glow / Outline / Outer Glow dzialaja niezaleznie w osobnych passach.

uniform sampler2D Sampler0;   // rece / przedmiot (alfa = maska)
uniform sampler2D Sampler1;   // silk_drape.png (R = jasnosc faldow)
uniform vec3 multiplier;      // kolor theme
uniform float mixFactor;      // 0 = pelna tkanina, >0 = domieszka oryginalnej reki/itemu
uniform float time;
uniform float shading;        // 0..1 - ile cieni modelu reki/itemu zostaje widoczne
uniform float aspect;         // szerokosc / wysokosc ekranu
uniform int rainbow;          // 1 = kolor tkaniny z teczy (jak Rainbow w Fill)
uniform float rainbowTime;
uniform float rainbowSpeed;
uniform float rainbowScale;

in vec2 TexCoord;
out vec4 OutColor;

vec3 hue2rgb(float h) {
    vec3 p = abs(fract(vec3(h) + vec3(0.0, 2.0/3.0, 1.0/3.0)) * 6.0 - 3.0);
    return clamp(p - 1.0, 0.0, 1.0);
}

float ramp(float n, float a, float b) {
    return clamp((n - a) / (b - a), 0.0, 1.0);
}

// powtarzanie lustrzane (bez szwow); mod() zawsze zwraca wartosc >= 0
float mirrorRepeat(float x) {
    return 1.0 - abs(1.0 - mod(x, 2.0));
}

void main() {
    vec4 source = texture(Sampler0, TexCoord);
    if (source.a < 0.01) discard;

    vec3 theme = clamp(multiplier, 0.0, 1.0);
    if (rainbow == 1) {
        // ten sam gradient teczy co w Fill
        theme = hue2rgb(fract((1.0 - TexCoord.y) * rainbowScale + rainbowTime * rainbowSpeed));
    }
    float asp = max(aspect, 0.5);

    // obrazek zajmuje 80% wysokosci ekranu od dolu, szerokosc zachowuje proporcje zdjecia;
    // zaczyna sie na x=0.40, wiec prawa reka (i przedmiot) lezy w jednym kafelku
    const float TILE_H = 0.80;
    const float IMG_ASPECT = 655.0 / 427.0;
    const float TILE_X0 = 0.40;
    float tileW = TILE_H * IMG_ASPECT / asp;
    float u = (TexCoord.x - TILE_X0) / tileW;
    float v = 1.0 - TexCoord.y / TILE_H;

    // bardzo delikatne "oddychanie" jedwabiu; czestotliwosci dobrane tak, ze czas
    // zawijany co 100 s nie robi skoku w animacji (2*pi*k/100)
    u += 0.005 * sin(time * 0.37699 + v * 5.0);
    v += 0.003 * sin(time * 0.62832 + u * 4.0);

    float n = texture(Sampler1, vec2(mirrorRepeat(u), mirrorRepeat(v))).r;

    // krzywe dopasowane do zdjecia (s = jasnosc koloru theme, w = domieszka bieli)
    float s = 0.38
            + 0.12 * ramp(n, 0.00, 0.22)
            + 0.24 * ramp(n, 0.22, 0.47)
            + 0.24 * ramp(n, 0.47, 0.72)
            + 0.02 * ramp(n, 0.72, 1.00);
    float w = 0.03
            + 0.09 * ramp(n, 0.00, 0.22)
            + 0.07 * ramp(n, 0.22, 0.47)
            + 0.12 * ramp(n, 0.47, 0.72)
            + 0.17 * ramp(n, 0.72, 0.84)
            + 0.17 * ramp(n, 0.84, 0.97)
            + 0.13 * ramp(n, 0.97, 1.00);

    vec3 silk = mix(theme * s, vec3(1.0), w);

    // zachowaj ksztalt reki / itemu (cienie modelu); "Keep Shadows" wylaczone = czyste 1:1
    float lum = dot(source.rgb, vec3(0.299, 0.587, 0.114));
    silk *= mix(1.0, clamp(lum * 1.45, 0.35, 1.15), clamp(shading, 0.0, 1.0));

    OutColor = vec4(clamp(mix(silk, source.rgb, clamp(mixFactor, 0.0, 1.0)), 0.0, 1.0), source.a);
}
