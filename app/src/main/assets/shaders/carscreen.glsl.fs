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
	vc.r = 1.0 - tc.a;
	vc.g = 1.0 - tc.a;
	vc.b = 1.0 - tc.a;

	vec4 result = vec4(0.0);
	float a = tc.r * 254.0;
	float b = vc.r * 254.0;
    float r = 254.0 - ( (254.0 - a) * (254.0 - b) / 254.0  );
	result.r = r / 254.0;

	a = tc.g * 254.0;
	b = vc.g * 254.0;
    r = 254.0 - ( (254.0 - a) * (254.0 - b) / 254.0  );
	result.g = r / 254.0;

	a = tc.b * 254.0;
	b = vc.b * 254.0;
    r = 254.0 - ( (254.0 - a) * (254.0 - b) / 254.0  );
	result.b = r / 254.0;

	result.a = tc.a * vc.a * vc.a;

	gl_FragColor = result;
}