#ifdef GL_ES
#define LOWP lowp
precision highp float;
#else
#define LOWP
#endif

varying LOWP vec4 v_color;
varying vec2 v_texCoords;

uniform sampler2D u_texture;

void main() {
	vec4 tc = v_color * texture2D(u_texture, v_texCoords);
	float gray = 0.21 * tc.r + 0.72 * tc.g + 0.07 * tc.b;
	gl_FragColor = vec4(gray, gray, gray, tc.a);
}
			