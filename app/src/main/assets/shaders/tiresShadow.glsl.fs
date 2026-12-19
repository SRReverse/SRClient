#ifdef GL_ES
#define LOWP lowp
precision highp float;
#else
#define LOWP
#endif

varying LOWP vec4 v_color;
varying vec2 v_texCoords0;

uniform sampler2D u_texture;
uniform float u_innerRadius;
uniform vec2 u_innerPos;
uniform vec2 u_vecUV;
uniform vec2 u_vecUV2;

float circle(vec2 st, vec2 pos, float radius) {
    float dst = distance(st, pos);
    float r0 = 0.5;
    float r1 = radius;

    float innerDst = distance(st, vec2(0.5, 0.5));

    float v = 1.0 - smoothstep(r0, r1, dst);
    v -= smoothstep(0.495, 0.5, innerDst);
    return v;
}

void main() {
	vec4 color = v_color * texture2D(u_texture, v_texCoords0);
    vec2 resolution = u_vecUV2 - u_vecUV;
    vec2 st = v_texCoords0 - u_vecUV;
    st /= resolution;

    color.a *= circle(st, u_innerPos, u_innerRadius);
	gl_FragColor = color;
}