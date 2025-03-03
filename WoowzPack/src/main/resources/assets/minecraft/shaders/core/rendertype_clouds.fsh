#version 150

#moj_import <fog.glsl>

uniform sampler2D Sampler0;

uniform vec4 ColorModulator;
uniform float FogStart;
uniform float FogEnd;
uniform vec4 FogColor;

in vec2 texCoord0;
in float vertexDistance;
in vec4 vertexColor;

out vec4 fragColor;

void main() {
    vec4 color = texture(Sampler0, texCoord0) * vertexColor * ColorModulator;
    if (color.a == 0) {
        discard;
    }

    float fogValue = vertexDistance < FogEnd ? smoothstep(0, FogEnd, vertexDistance) : 1.0;
	float vertexDistanceAlpha = vertexDistance/2;
	float fogValueAlpha = vertexDistanceAlpha < FogEnd ? smoothstep(FogStart, FogEnd, vertexDistanceAlpha) : 1.0;
    fragColor = vec4(mix(color.rgb, FogColor.rgb, fogValue * FogColor.a), 1-fogValueAlpha);
}
