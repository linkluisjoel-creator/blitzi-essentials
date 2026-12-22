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
    c = (c - 0.5) * Contrast + 0.5;
    float luma = dot(c, vec3(0.2126, 0.7152, 0.0722));
    // Vibrance: blasse Farben werden stärker verstärkt als schon kräftige (wirkt natürlicher)
    float chroma = max(c.r, max(c.g, c.b)) - min(c.r, min(c.g, c.b));
    float sat = Saturation > 1.0 ? 1.0 + (Saturation - 1.0) * (1.4 - 0.8 * chroma) : Saturation;
    c = mix(vec3(luma), c, sat);
    c *= Tint.rgb;
    fragColor = vec4(clamp(c, 0.0, 1.0), 1.0);
}
