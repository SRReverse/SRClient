#ifdef GL_ES
#define LOWP lowp
precision highp float;
#else
#define LOWP
#endif

varying LOWP vec4 v_color;
varying vec2 v_texCoords0;
varying vec2 v_texCoords1;

uniform sampler2D u_texture0;
uniform sampler2D u_texture1;

void main() {
	vec4 tc0 = v_color * texture2D(u_texture0, v_texCoords0);
	vec4 tc1 = v_color * texture2D(u_texture1, v_texCoords1);
	vec4 color = mix(tc0, tc1, tc1.a);
    color.a = tc0.a;
	gl_FragColor = color;
}