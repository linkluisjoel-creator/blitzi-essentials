#version 330

// Blitzi Essentials – Farbfilter: Helligkeit, Kontrast, Sättigung und Farbton (warm/kalt)

uniform sampler2D InSampler;

in vec2 texCoord;

layout(std140) uniform SamplerInfo {
    vec2 OutSize;
    vec2 InSize;
};

layout(std140) uniform ColorGrade {
    vec4 Tint;
    float Saturation;
    float Contrast;
    float Brightness;
    float Pad;
};

out vec4 fragColor;

void main() {
    vec3 c = texture(InSampler, texCoord).rgb;
    c *= Brightness;
    // Mitteltöne leicht anheben, damit dunkles Laub nicht matschig wird
    c = pow(clamp(c, 0.0, 1.0), vec3(Saturation > 1.0 ? 0.9 : 1.0));
    // weiche S-Kurve statt harter Kontrast (Lichter und Schatten bleiben sauber)
    vec3 s = c * c * (3.0 - 2.0 * c);
    c = mix(c, s, clamp(Contrast - 1.0, 0.0, 1.0) * 2.5);
    c = (c - 0.5) * min(Contrast, 1.0) + 0.5;
    float luma = dot(c, vec3(0.2126, 0.7152, 0.0722));
    // Vibrance: blasse Farben werden stärker verstärkt als schon kräftige (wirkt natürlicher)
    float chroma = max(c.r, max(c.g, c.b)) - min(c.r, min(c.g, c.b));
    float sat = Saturation > 1.0 ? 1.0 + (Saturation - 1.0) * (1.25 - 0.85 * chroma) : Saturation;
    c = mix(vec3(luma), c, sat);
    c *= Tint.rgb;
    fragColor = vec4(clamp(c, 0.0, 1.0), 1.0);
}
