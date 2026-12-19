#ifdef GL_ES
#define LOWP lowp
precision mediump float;
#else
#define LOWP
#endif
#define M_PI 3.1415926535897932384626433832795

varying LOWP vec4 v_color;
varying vec2 v_texCoords0;
varying vec4 v_position;

uniform sampler2D u_texture;
uniform float u_angle;
uniform float u_start_angle;
uniform vec2 u_vecUV;
uniform vec2 u_vecUV2;

void main() {
	vec4 color = v_color * texture2D(u_texture, v_texCoords0);

    vec2 resolution = u_vecUV2 - u_vecUV;
    vec2 st = v_texCoords0 - u_vecUV;
    st /= resolution;

    vec2 toCenter = vec2(0.5, 0.5) - st;

    float angle = atan(toCenter.y, toCenter.x) + M_PI + u_start_angle;

    if (angle > 2.0 * M_PI) {
    angle -= 2.0 * M_PI;
    }

    float min_a = min(u_start_angle, u_angle);
    float max_a = max(u_start_angle, u_angle);

//    if (angle > min_a && angle < max_a) {
    if (angle > u_angle - u_start_angle) {
        color *= 0.5;
        color.a *= 0.25;
    }

    gl_FragColor = color;
}