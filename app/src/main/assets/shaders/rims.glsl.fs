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
uniform float u_outerRadius;
uniform vec2 u_innerPos;
uniform vec2 u_outerPos;
uniform vec2 u_vecUV;
uniform vec2 u_vecUV2;

float circleCrop(vec2 st, vec2 innerPos, float outerRadius, vec2 outerPos, float innerRadius) {
    float dst = distance(st, innerPos);
    float r0 = outerRadius;

    float innerDst = distance(st, outerPos);
    float r1 = innerRadius;

    float v = smoothstep(r1 * 0.95, r1, dst);
    //v -= smoothstep(r0, r0 * 1.05, innerDst);
    v -= smoothstep(r0 * 0.95, r0, innerDst);
    return v;
}

void main() {
	vec4 color = v_color * texture2D(u_texture, v_texCoords0);
	//vec4 color = texture2D(u_texture, v_texCoords0);

    vec2 resolution = u_vecUV2 - u_vecUV;
    vec2 st = v_texCoords0 - u_vecUV;
    st /= resolution;

    color.a *= circleCrop(st, u_innerPos, u_outerRadius, u_outerPos, u_innerRadius);
    //color.a = circleCrop(st, u_innerPos, u_outerRadius, u_outerPos, u_innerRadius);

	gl_FragColor = color;
}