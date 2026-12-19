#ifdef GL_ES
#define LOWP lowp
precision mediump float;
#else
#define LOWP
#endif

varying LOWP vec4 v_color;
varying vec2 v_texCoords0;

uniform sampler2D u_texture;
uniform vec2 u_resolution;
uniform float u_time;

float rand(vec2 value, float mul) {
    return fract( sin( dot(value.xy, vec2(1.2, 1.3)) ) * mul );
}

void main() {
    vec4 textureColor = texture2D(u_texture, v_texCoords0);

	vec2 st = gl_FragCoord.xy / u_resolution;

    float time = u_time * 0.5 + 5.0 + textureColor.a;
    st *= 6.0;

    vec2 pos = ceil(st);
    float c1 = rand(pos, time * 2.3);
    float c2 = rand(pos, time * 1.1);

    vec3 result = vec3(min(c1, c2) - 0.7);
	gl_FragColor = vec4(result, 0.4);
}