#ifdef GL_ES
#define LOWP lowp
precision highp float;
#else
#define LOWP
#endif

varying LOWP vec4 v_color;
varying vec2 v_texCoords0;

uniform sampler2D u_texture;

void main() {
	vec4 tc = texture2D(u_texture, v_texCoords0);
	vec4 vc = v_color;
	gl_FragColor = vec4(
        tc.r * vc.r * vc.a * tc.a,
        tc.g * vc.g * vc.a * tc.a,
        tc.b * vc.b * vc.a * tc.a,
        tc.a * vc.a * vc.a
	);
}