#ifdef GL_ES
#define LOWP lowp
precision mediump float;
#else
#define LOWP
#endif

varying LOWP vec4 v_color;
varying vec2 v_texCoords0;
varying vec4 v_position;

uniform sampler2D u_texture;
uniform float u_angle;
uniform vec2 u_vecUV;
uniform vec2 u_vecUV2;

void main() {
	vec4 color = v_color * texture2D(u_texture, v_texCoords0);

    vec2 resolution = u_vecUV2 - u_vecUV;
    vec2 st = v_texCoords0 - u_vecUV;
    st /= resolution;

    vec2 toCenter = vec2(0.5) - st;
    float angle = (atan(toCenter.y, toCenter.x) + 3.14) / 6.28;

    float a = step(angle, u_angle);
    color.a = min(color.a, a);

    gl_FragColor = color;
}