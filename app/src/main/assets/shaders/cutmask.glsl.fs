#ifdef GL_ES
#define LOWP lowp
precision highp float;
#else
#define LOWP
#endif

varying LOWP vec4 v_color;
varying vec2 v_texCoords0;
varying vec2 v_texCoords1;

uniform sampler2D u_texture;
uniform sampler2D u_texture1;

void main() {
    /* texture */
	vec4 tc0 = v_color * texture2D(u_texture, v_texCoords0);
	/* mask */
	vec4 tc1 = v_color * texture2D(u_texture1, v_texCoords0);
	vec4 color = vec4(tc0.r, tc0.g, tc0.b, tc0.a * (1.0 - tc1.a));
	//vec4 color = vec4(tc1.r, tc1.g, tc1.b, tc1.a);
	//vec4 color = vec4(tc0.r, tc0.g, tc0.b, tc0.a);
	gl_FragColor = color;

	//gl_FragColor = vec4(1.0, 0.0, 0.0, 1.0);
}