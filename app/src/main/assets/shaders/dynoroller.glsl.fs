#ifdef GL_ES
#define LOWP lowp
precision highp float;
#else
#define LOWP
#endif

varying LOWP vec4 v_color;
varying vec2 v_texCoords0;

uniform sampler2D u_texture;
uniform float u_angle;
uniform vec2 u_vecUV;
uniform vec2 u_vecUV2;

//uniform float u_u;
//uniform float u_u2;
//uniform float u_v;
//uniform float u_v2;

mat2 rotate2d(float _angle){
    return mat2(cos(_angle), -sin(_angle), sin(_angle),cos(_angle));
}

void main() {
	vec4 color = v_color * texture2D(u_texture, v_texCoords0);

    vec2 resolution = u_vecUV2 - u_vecUV;
    vec2 st = v_texCoords0 - u_vecUV;
    st /= resolution;

    st -= vec2(0.5);
    st *= rotate2d( -u_angle );
    st += vec2(0.5);

    float a = clamp(st.y, 0.0, 1.0);
    color.a *= step(a, 0.4);

	gl_FragColor = color;
}