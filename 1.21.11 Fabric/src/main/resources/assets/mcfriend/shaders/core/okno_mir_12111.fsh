#version 150

layout(std140) uniform CameraDraw {
    mat4 ViewProjection;
    vec4 OffsetMode;
    vec4 LightAlphaRadius;
    vec4 CutEndPosition;
    vec4 FogCenterFeet;
    vec4 FogWater;
    vec4 WaterMaskSize;
    vec4 CapTint;
    vec4 Reserved;
};

#define ChunkOffset OffsetMode.xyz
#define Mode OffsetMode.w
#define SkyFactor LightAlphaRadius.x
#define SkyTint vec3(LightAlphaRadius.y, LightAlphaRadius.y, 1.0)
#define Gamma 1.0
#define Lift 0.25
#define AlphaCut LightAlphaRadius.z
#define CutRadius LightAlphaRadius.w
#define CutTo CutEndPosition.xyz
#define CutEnd CutEndPosition.w
#define FogCenter FogCenterFeet.xyz
#define CutFeet FogCenterFeet.w
#define FogTint FogWater
#define WaterFrom FogWater.w
#define WaterTo WaterMaskSize.x
#define MaskSize WaterMaskSize.yz
#define FogFrom 22.0
#define FogTo 30.0
#define ColorModulator vec4(1.0)


// Mir vokrug Bori v okne: vyrez i tuman (OKNO-BORI p. 26, 29).
// Vyrez: chto mezhdu kameroy i Boryey (truba radiusom CutRadius ot kamery k ego seredine, ne dohodya do nego),
// ne risuetsya. Nizhe CutFeet (chut vyshe kraya bloka nad ego nogami) ne rezhem: pol, kray yamy, nizkaya stupenka.
// Tri prohoda (Mode):
//   1 maska    gde vyrez chto-to srezal - otmetit (svoya kartinka bez glubiny)
//   2 kryshka  tam, gde otmecheno, zadnie grani sploshnyh blokov - iznanka v teni: srez ushel v sploshnoe (stvol, gora)
//              (vnutri sploshnogo graney net); za srezannoy listvoy i travoy zadnih graney net - vidna dal i nebo
//   0 kak est  vse, krome srezannogo; chto blizhe kryshki - poverh nee
// Tuman: ot Bori, ne ot kamery: dalshe FogTo blokov po storonam ili vverh-vniz - tsvet neba.
// Pod vodoy (OKNO-BORI p. 37): eshche tuman vody ot kamery, rovno ot WaterFrom do WaterTo, kak u igry; FogTint togda - tsvet vody.
// Ne v vode - WaterTo ne bolshe WaterFrom, tumana vody net.

uniform sampler2D Sampler0;
uniform sampler2D MaskSampler;


in vec3 worldPos;
in vec4 vertexColor;
in vec2 texCoord0;

out vec4 fragColor;

void main() {
    vec4 color = texture(Sampler0, texCoord0) * vertexColor * ColorModulator;
    if (color.a < AlphaCut) {
        discard;
    }

    bool cut = false;
    float len2 = dot(CutTo, CutTo);
    if (len2 > 0.0001 && worldPos.y > CutFeet) {
        float t = dot(worldPos, CutTo) / len2;
        cut = t > 0.0 && t < CutEnd && distance(worldPos, CutTo * t) < CutRadius;
    }

    vec3 rel = worldPos - FogCenter;
    float d = max(length(rel.xz), abs(rel.y));
    float fog = d <= FogFrom ? 0.0 : (d < FogTo ? smoothstep(FogFrom, FogTo, d) : 1.0);
    float water = WaterTo > WaterFrom ? clamp((length(worldPos) - WaterFrom) / (WaterTo - WaterFrom), 0.0, 1.0) : 0.0;

    if (Mode > 1.5) {
        if (gl_FrontFacing || cut || texture(MaskSampler, gl_FragCoord.xy / MaskSize).r < 0.5) {
            discard;
        }
        // Iznanka bloka v teni: tak srez vyglyadit vydolblennym, a ne chernym pyatnom; daleko - temnaya "zemlya". Pod vodoy - v tumane vody.
        fragColor = vec4(mix(mix(color.rgb * 0.5, CapTint.rgb, fog), FogTint.rgb, water), 1.0);
        return;
    }

    fog = max(fog, water);

    if (Mode > 0.5) {
        if (!cut) {
            discard;
        }
        fragColor = vec4(1.0);
        return;
    }

    if (cut) {
        discard;
    }

    fragColor = vec4(mix(color.rgb, FogTint.rgb, fog), color.a);
}
