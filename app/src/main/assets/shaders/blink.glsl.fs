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
uniform vec2 u_size;
uniform vec2 u_position;
uniform vec2 u_resolution;
uniform vec2 u_world_size;
uniform float u_time;
uniform float u_animation_speed;

float circle(vec2 st, vec2 pos, float radius, float outerSmoth, float innerSmoth, float innerSize) {
    float dst = distance(st, pos);
    float r0 = radius;
    float r1 = r0 - innerSmoth - innerSize; // inner smoth
    float r2 = r0 - innerSize;
    float r3 = r0;
    float r4 = r0 + outerSmoth; // outer smoth

    float v = smoothstep(r1, r2, dst);
    v -= smoothstep(r3, r4, dst);
    return v;
}


void main() {
	// vec4 color = v_color * texture2D(u_texture, v_texCoords0);
	vec4 color0 = texture2D(u_texture, v_texCoords0);

	vec2 st = gl_FragCoord.xy/u_resolution;
    vec2 pos = u_position/u_world_size;
    vec2 size = u_size/u_world_size;

    float aspect = u_resolution.y / u_resolution.x;
    vec2 shape_st = st;
    shape_st.y *= aspect;
    vec2 shape_pos = pos;
    shape_pos.y *= aspect;

    float time = fract(u_time * u_animation_speed) * 1.57;// PI * 0.5;
    float blink_alpha = 1.0 - abs(sin(time));
    float radius = size.x * 0.4;
    float radius_blink = radius * 0.5;
    float radius_wave = abs(sin(time)) * radius * 0.9 + radius_blink;

    shape_pos.x += size.x * 0.5;
    shape_pos.y += size.y * 0.5 * aspect;

    float c_outer = circle(shape_st, shape_pos, radius_wave, radius * 0.5, radius * 0.8, radius * 0.5);
    float c_inner = circle(shape_st, shape_pos, radius_blink, radius_blink * 0.8, 0.0, radius_blink);

    vec4 color = vec4(1.0 - color0);
    color.r = blink_alpha;
    color.g = blink_alpha * 2.0;
    color.a = c_outer * blink_alpha;

    vec4 color2 = vec4(c_inner * blink_alpha * 0.3);

    vec4 result = color + color2;
    //result.a *= 0.6;
	gl_FragColor = result;
}