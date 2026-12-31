package UI;

import static org.lwjgl.glfw.GLFW.*;

import java.awt.Color;
import java.awt.event.MouseListener;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.DoubleBuffer;

import javax.imageio.ImageIO;

import org.lwjgl.BufferUtils;

import LevelEdit.LevelEditor;
import Logic.Vector2;
import Logic.Collision.Rectangle;
import Main.Game;
import Main.Start;
import Rendering.Camera;

public class UI {
	//logic
	static int cursor_w, cursor_h, title_w, title_h;
	static Vector2 current_mouse_pos;
	static MouseListener mouse_listener;
	static boolean in_main_menu;
	public static boolean in_pause_menu;
	static Button[] buttons = new Button[0];
	static int title_id, cursor_id, cursor_hover_id, pause_id;
	static Color pause = new Color(39, 65, 86, 192);
	public static DoubleBuffer xmouse = BufferUtils.createDoubleBuffer(1), ymouse = BufferUtils.createDoubleBuffer(1);
	
	public static boolean cursor_hover_state = false;	
	//visual & spacing
	
	//top left corner of everything
	static int padding = 20;
	static Vector2 button_dimensions = new Vector2(34, 11);
	static int button_spacing = 5;
	
	//main menu offsets
	static Vector2 corner_offset;
	static Vector2 title_offset;
	
	static Vector2 main_play_button_offset;
	static Vector2 main_options_button_offset;
	static Vector2 main_quit_button_offset;
	
	//pause menu offsets
	static Vector2 pause_play_button_offset;
	static Vector2 pause_options_button_offset;
	static Vector2 pause_quit_button_offset;
	
	public static void main_menu() {
		in_main_menu = true;
		
		main_init();
		
		Start.count = 0;
		do {
			long a = System.currentTimeMillis();
			current_mouse_pos();
			current_mouse_pos = convert_mouse_pos(new Vector2(xmouse.get(0), ymouse.get(0)), Start.cam.pos);
			
			hovering();
			//for (int x = 0; x<buttons.length; x++) buttons[x].on_button(current_mouse_pos);
			
			//draw & update script
			draw_main();
			Start.paint_frame();
			//Start.g.drawImage(Start.op.filter(Start.imgs[Start.count % 2], null), 0, 0, Start.pane);
			Start.count++;
			
			long b = System.currentTimeMillis();
			
			try {Thread.sleep(Math.max(1000/60 - (b -     a), 0)); }catch(Exception e) {e.printStackTrace();}			
			
		}while(in_main_menu);
		
		//TODO: remember
		// Start.frame.removeMouseListener(mouse_listener);
		
		if (Start.choice == 0) {
			Start.in_game = true;
			Game.game();
			
		}
		if (Start.choice == 1) {
			Camera.pixel_size = Camera.pixel_size_edit;
			// Start.pane.setSize(Start.pane.getWidth() * Camera.tile_size * 200, 200 * Start.pane.getHeight() * Camera.tile_size);
			
			LevelEditor.level_editor();
		}
		if (Start.choice == 2) ;//options
	}
	public static void hovering() {
		for (int x = 0; x<buttons.length; x++) {
			if (buttons[x].on_button(current_mouse_pos)) {
				cursor_hover_state = true;
				return;
			}
		}
		cursor_hover_state = false;
	}
	public static void start_pause_menu() {
		in_pause_menu = true;
		
		pause_init();
	}
	public static void update_pause_menu() {
		current_mouse_pos();
		current_mouse_pos = convert_mouse_pos(new Vector2(xmouse.get(0), ymouse.get(0)), Start.cam.pos);
	}
	public static void end_pause_menu() {
		// Start.frame.removeMouseListener(mouse_listener);
		
		in_pause_menu = false;
	}
	
	//visual
	public static void draw_main() {
		//TODO: put in proper dimensions
		new Rectangle(0, 0, Start.cam.back_w, Start.cam.back_h).draw_with_sprite(Start.cam.back_id, Start.cam.pos.x, Start.cam.pos.y, 0, 0, 1, 1);
		//TODO: draw background
		
		new Rectangle(title_offset.x, title_offset.y, title_w, title_h).draw_with_sprite(title_id, Start.cam.pos.x, Start.cam.pos.y, 0, 0, 1, 1);
		
		for (int x = 0; x<buttons.length; x++) buttons[x].draw_button(Start.cam.pos.x, Start.cam.pos.y, "game");
		
		if (!cursor_hover_state) {
			new Rectangle(current_mouse_pos.x + 4, current_mouse_pos.y - 4, cursor_w, cursor_h).draw_with_sprite(cursor_id, Start.cam.pos.x, Start.cam.pos.y, 0, 0, 1, 1);
		}
		if (cursor_hover_state) {
			new Rectangle(current_mouse_pos.x + 4, current_mouse_pos.y - 4, cursor_w, cursor_h).draw_with_sprite(cursor_hover_id, Start.cam.pos.x, Start.cam.pos.y, 0, 0, 1, 1);
		}
		
		
		// new Rectangle(0, 0, 0, 0).draw_with_sprite(g, Start.cam.pos.x, Start.cam.pos.y, rotateImageByDegrees(title, (System.currentTimeMillis() % 5000) / 5000.0 * 360));
		
		//current_mouse_pos.draw_node(g, Start.cam.pos.x, Start.cam.pos.y, Color.green);
		
		//TODO: draw title screen + other text
	}
	
	public static void draw_pause() {
		Start.cam.gpu.draw_sprite(pause_id, Start.cam.pos, Camera.res_width, Camera.res_height, 0, 0, 1, 1);
		
		for (int x = 0; x<buttons.length; x++) buttons[x].draw_button(Start.cam.pos.x, Start.cam.pos.y, "game");
		
		if (!cursor_hover_state) {
			new Rectangle(current_mouse_pos.x + 4, current_mouse_pos.y - 4, cursor_w, cursor_h).draw_with_sprite(cursor_id, Start.cam.pos.x, Start.cam.pos.y, 0, 0, 1, 1);
		}
		if (cursor_hover_state) {
			new Rectangle(current_mouse_pos.x + 4, current_mouse_pos.y - 4, cursor_w, cursor_h).draw_with_sprite(cursor_hover_id, Start.cam.pos.x, Start.cam.pos.y, 0, 0, 1, 1);
		}
		
		//current_mouse_pos.draw_node(g, Start.cam.pos.x, Start.cam.pos.y, Color.red);
	}
	
	//start assets
	public static void main_init() {


		start_sprites();
		// start_mouse_listener();
		corner_offset = new Vector2(-Camera.res_width / 2 + padding, Camera.res_height / 2 - padding);
		title_offset = new Vector2(corner_offset.x + title_w / 2, corner_offset.y - title_h / 2);
		
		//main menu setup
		buttons = new Button[] {
				new Button(corner_offset.x + button_dimensions.x / 2, - padding / 2, button_dimensions.x, button_dimensions.y, "play ", Button::main_play_function),
				new Button(corner_offset.x + button_dimensions.x / 2, - button_dimensions.y - button_spacing - padding / 2, button_dimensions.x, button_dimensions.y, "editor ", Button::level_edit_function),
				new Button(corner_offset.x + button_dimensions.x / 2, - 2 * (button_dimensions.y + button_spacing) - padding / 2, button_dimensions.x, button_dimensions.y, "options ", Button::main_options_function),
				new Button(corner_offset.x + button_dimensions.x / 2, - 3 * (button_dimensions.y + button_spacing) - padding / 2, button_dimensions.x, button_dimensions.y, "quit ", Button::main_quit_function)
		};

		pause_id = Start.cam.gpu.get_color_id(pause);
	}
	public static void pause_init() {
		// start_sprites();
		// start_mouse_listener();
		corner_offset = new Vector2(Start.cam.pos.x - Camera.res_width / 2 + padding, Start.cam.pos.y + Camera.res_height / 2 - padding);
		title_offset = new Vector2(corner_offset.x + title_w / 2, corner_offset.y - title_h / 2);
		
		//pause menu setup
		buttons = new Button[] {
				new Button(Start.cam.pos.x, Start.cam.pos.y + button_dimensions.y + button_spacing, button_dimensions.x, button_dimensions.y, "play ", Button::pause_play_function),
				new Button(Start.cam.pos.x, Start.cam.pos.y + 0, button_dimensions.x, button_dimensions.y, "options ", Button::pause_options_function),
				new Button(Start.cam.pos.x, Start.cam.pos.y - button_dimensions.y - button_spacing, button_dimensions.x, button_dimensions.y, "quit ", Button::pause_quit_function)
		};
	}
	public static void mouse_clicked(int button, int action) {
		if (button != GLFW_MOUSE_BUTTON_LEFT || action != GLFW_PRESS) return;
		if (!in_main_menu && !in_pause_menu) return;
		for (int x = 0; x<buttons.length; x++) buttons[x].button_clicked(current_mouse_pos);
	}
	public static void current_mouse_pos() {
		glfwGetCursorPos(Start.window, xmouse, ymouse);
	}
	public static Vector2 convert_mouse_pos(Vector2 in, Vector2 pos) {
		return new Vector2(pos.x - (Start.mode.width() / 2 - in.x) / Camera.pixel_size, pos.y - (in.y - Start.mode.height() / 2) / Camera.pixel_size);
		//return new Vector2((int)(Start.cam.pos.x + in.x - Game.pane.getWidth()/2) / Camera.pixel_size, (int)(Game.pane.getHeight()/2 + Start.cam.pos.y - in.y) / Camera.pixel_size);
	}
	
	public static void start_sprites() {
		try {
			BufferedImage title_temp = ImageIO.read(UI.class.getResource("/UI_textures/symbio_title.png"));
			BufferedImage cursor_temp = ImageIO.read(UI.class.getResource("/UI_textures/cursor.png")).getSubimage(0, 0, 8, 8);
			BufferedImage cursor_h_temp = ImageIO.read(UI.class.getResource("/UI_textures/cursor.png")).getSubimage(8, 0, 8, 8);

			title_w = title_temp.getWidth(); title_h = title_temp.getHeight();
			cursor_w = cursor_temp.getWidth(); cursor_h = cursor_temp.getHeight();

			title_id = Start.cam.gpu.load_texture(title_temp, false);
			cursor_id = Start.cam.gpu.load_texture(cursor_temp, false);
			cursor_hover_id = Start.cam.gpu.load_texture(cursor_h_temp, false);

		
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
}
