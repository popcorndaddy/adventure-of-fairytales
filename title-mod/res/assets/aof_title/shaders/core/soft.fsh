#version 150
// like Minecraft's position_tex_color, but faint pixels are kept: glows and clouds fade all the way out
uniform sampler2D Sampler0; uniform vec4 ColorModulator;
in vec2 uv; in vec4 tint;
out vec4 fragColor;
void main() { fragColor = texture(Sampler0, uv) * tint * ColorModulator; }
