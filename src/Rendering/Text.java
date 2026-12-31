package Rendering;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.IOException;

import javax.imageio.ImageIO;

import Logic.Vector2;
import Logic.Collision.Rectangle;
import Logic.Utilities.Utility;
import Main.Start;

public class Text {
	//String rendering
	public static String font_name = "/UI_textures/symbio_font.png";
	//maybe make two fonts, leveleditor and normal game font?
	public static int font_id;
	public static float[][] symbio_font = new float[50][2];
	public static float multx, multy;
	public static char[] symbio_font_dictionary = {
			'0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 
			'.', ',', '\'', '?', '!', '-', '*', '(', ')', ':',
			'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i', 'j', 
			'k', 'l', 'm', 'n', 'o', 'p', 'q', 'r', 's', 't', 
			'u', 'v', 'w', 'x', 'y', 'z', '/', ' ', '~', '~'
			};
	public static int text_width = 3, text_height = 5;
	public static int h_spacing = 1, v_spacing = 2;
	public static int EDIT_MULT = 1;
	public static Color font_color = Color.red;
	
	//draw logic
	public static void draw_string(double xin, double yin, String location, String in, Rectangle bounds, int padding) {
		
		if (in == null) return;
		
		bounds.draw(xin, yin, false);
		String[] sep = Utility.separate((in + " ").toLowerCase());
		
		Vector2 place = new Vector2((int)(bounds.pos.x - bounds.width / 2 + padding), (int)(bounds.pos.y + bounds.height / 2 - padding));
			
		for (int x = 0; x<sep.length; x++) {
			if (place.x + sep[x].length() * (text_width + 1) > bounds.pos.x + bounds.width / 2 - padding) {
				place = new Vector2((int)(bounds.pos.x - bounds.width / 2 + padding), place.y - text_height - v_spacing);
			}
			
			for (int y = 0; y<sep[x].length(); y++) {
				Vector2 center = new Vector2(place.x + text_width / 2.0, place.y - text_height / 2.0);
				Start.cam.gpu.draw_sprite(font_id, center, text_width, text_height, symbio_font[char_match(sep[x].charAt(y))][0], symbio_font[char_match(sep[x].charAt(y))][1], symbio_font[char_match(sep[x].charAt(y))][0] + multx * text_width, symbio_font[char_match(sep[x].charAt(y))][1] + multy * text_height);
				place.x += (text_width + h_spacing) * (location.equals("edit") ? EDIT_MULT : 1);
			}
			place.x += (text_width + h_spacing) * (location.equals("edit") ? EDIT_MULT : 1);
		}
	}
	public static int text_width(String in) {
		return (in.length()) * (text_width + h_spacing) * (Start.location.equals("EDIT") ? EDIT_MULT : 1);
	}
	public static int text_height() {
		return text_height * (Start.location.equals("EDIT") ? EDIT_MULT : 1);
	}
	public static int char_match(char in) {
		for (int x = 0; x<symbio_font_dictionary.length; x++) {
			if (symbio_font_dictionary[x] == in) return x;
		}
		return 0;
	}
	
	//setup logic
	public static void init_UI() {
		start_font(font_name);
	}
	public static void start_font(String in) {
		try {
			BufferedImage source = Utility.replace_color(ImageIO.read(Text.class.getResource(in)), font_color);
			font_id = Start.cam.gpu.load_texture(source, false);

			multx = 1.0f / source.getWidth(); 
			multy = 1.0f / source.getHeight();

			for (int x = 0; x<symbio_font.length; x++) {
				symbio_font[x] = new float[] {(x % 10) * text_width * multx, (x / 10) * text_height * multy};
			}
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
}
