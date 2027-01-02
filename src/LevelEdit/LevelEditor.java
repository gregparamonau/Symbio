package LevelEdit;

import static org.lwjgl.glfw.GLFW.*;

import java.awt.Color;

import DataManager.DataManager;
import Logic.Vector2;
import Logic.Collision.Line;
import Logic.Collision.Rectangle;
import Main.Start;
import Rendering.Camera;
import Rendering.Text;
import UI.OptionPane;
import UI.UI;

public class LevelEditor {
	public static int frame_rate = 60;
	
	public static int grid_size = 8;
	public static int room_to_tile = 16;
	
	public static boolean in_room_editor = false;
	
	//overall editor stuff
	public static Vector2 pos = new Vector2(0, 0);
	public static Vector2 click = new Vector2(0, 0), click_save;
	public static Vector2 mouse_pos = new Vector2(0, 0);
	
	public static boolean mouse_pressed = false;
	
	public static void level_editor() {
		
		add_mouse_functions();
		add_key_functions();
		
		//init different aspects
		GameEditor.rooms_display = DataManager.load_rects(grid_size, room_to_tile);
		
		//int count = 0;
		do {
			
			long a = System.currentTimeMillis();
			
			if (Start.o_pane!= null) Start.o_pane.update();
			
			draw_view();
			
			Start.paint_frame();
			
			Start.count++;//Start.g.drawImage(Start.imgs[count%2], 0, 0, Start.pane);
			
			update();
			
			long b = System.currentTimeMillis();
			
			//System.out.println("LEVEL EDITOR DT: " + (b - a));
			
			try {
				Thread.sleep(Math.max((int)(1000 / frame_rate - (b - a)), 0));
			}catch(Exception e) {
				e.printStackTrace();
			}
		}while(true);
		
	}
	public static void update() {
		//System.out.println(select[0] + " " + select[1]);
		
		mouse_pos = mouse_pos();
		
		//System.out.println(mouse_pos);
		
		//in overall editor
		if (!in_room_editor) {
			GameEditor.update();
		}
		
		if (in_room_editor) RoomEditor.update();
		
		//TODO: room editor
	}
	public static void draw_view() {
		Start.cam.gpu.set_camera(pos.x, pos.y);

		//white background
		Rectangle temp = new Rectangle(pos.x, pos.y, Camera.res_width, Camera.res_height);
		temp.fill = Color.white;
		temp.draw(pos.x, pos.y, false);

		draw_grid();
		
		//overall editor
		if (!in_room_editor) {
			GameEditor.draw_view();
		}
		
		//room_editor
		if (in_room_editor) {
			RoomEditor.draw_view();
		}
		
		if (Start.o_pane != null) Start.o_pane.draw(pos.x, pos.y, "edit");
		
		Text.draw_string(LevelEditor.pos.x, LevelEditor.pos.y, "edit", "" + LevelEditor.pos, new Rectangle(LevelEditor.pos.x - 80, LevelEditor.pos.y + 70, 100, 10), 3);
		//g.setColor(Color.black);
		//g.drawString("pos: " + LevelEditor.pos, 50, 50);
		
		click.draw_node(pos.x, pos.y, Color.green);
		mouse_pos.draw_node(pos.x, pos.y, Color.blue);
	}
	public static void draw_grid() {
		Color col = new Color(210, 210, 210);
		
		double left = pos.x - Camera.res_width / 2, right = pos.x + Camera.res_width / 2;
		double bottom = pos.y - Camera.res_height / 2, top = pos.y + Camera.res_height / 2;
		
		//vertical lines
		for (double x = Math.floor(left / grid_size) * grid_size; x <= right; x += grid_size) {
			new Line(new Vector2(x + 0.5, bottom), new Vector2(x + 0.5, top)).draw_line(col, pos.x, pos.y, false);
		}
		//horizontal lines
		for (double y = Math.floor(bottom / grid_size) * grid_size; y <= top; y += grid_size) {
			new Line(new Vector2(left, y + 0.5), new Vector2(right, y + 0.5)).draw_line(col, pos.x, pos.y, false);
		}
	}
	public static void add_mouse_functions() {
		glfwSetMouseButtonCallback(Start.window, (win, button, action, mods) -> {
			if (action == GLFW_PRESS) {

				click = mouse_pos();
				
				if (Start.o_pane != null) {
					OptionPane current_pane = Start.o_pane;
					// System.out.println(Start.o_pane);
					for (int x = 0; x<current_pane.buttons.length; x++) {
						current_pane.buttons[x].button_clicked(click);
					}
					return;
				}
				
				// System.out.println("c: " + click);
				//overall game editor
				if (!in_room_editor) {
					GameEditor.mouse_pressed_function(button);	
				}
				
				if (in_room_editor) {
					RoomEditor.mouse_pressed_function(button);
				}
			}
			else if (action == GLFW_RELEASE) {
				if (!in_room_editor) {
					GameEditor.mouse_released_function(button);
				}
				
				if (in_room_editor) {
					RoomEditor.mouse_released_function(button);
				}
			}
		});
	}
	public static void add_key_functions() {
		glfwSetKeyCallback(Start.window, (win, key, scancode, action, mods) -> {
			if (action == GLFW_REPEAT || action == GLFW_PRESS) {
				if (Start.typing) {
					if (key == 259) {
						if (Start.o_pane.input_text.equals("")) return;
						Start.o_pane.input_text = Start.o_pane.input_text.substring(0, Start.o_pane.input_text.length() - 1);
						Start.o_pane.buttons[0].text = Start.o_pane.input_text;
						return;
					}
					
					if (action == GLFW_PRESS && key == 257) {
						Start.o_pane.run.run();
						
						Start.o_pane.done();
						
						Start.typing = false;
						return;
					}
					return;
				}

				if (key == 263) pos.x -= grid_size;
				if (key == 262) pos.x += grid_size;
				
				if (key == 265) pos.y += grid_size;
				if (key == 264) pos.y -= grid_size;

				//'p' to end
				if (action == GLFW_PRESS && key == 80) {
					
					if (in_room_editor) {
						DataManager.save(RoomEditor.room, RoomEditor.room_editing, grid_size, false, DataManager.DATA_FILE);
					}
					System.exit(0);
				}
				
				//s to save to backup
				if (action == GLFW_PRESS && key == 83) {
					DataManager.save(RoomEditor.room, RoomEditor.room_editing, grid_size, false, DataManager.BACKUP);

				}
				
				// System.out.println("PRESSED: " + e.getKeyCode());
			}
			if (action == GLFW_REPEAT) {

			}
			if (action == GLFW_RELEASE) {

			}
		});

		glfwSetCharCallback(Start.window, (win, codepoint) -> {
			if (!Start.typing) return;
			char c = (char) codepoint;
			if (!Start.typing) return;
			
			if (!Character.isLetterOrDigit(c) && !Character.isSpaceChar(c) && "!@#$%^&*()-_=+[{]}\\|;:'\",<.>/?".indexOf(c) == -1) return;
			
			Start.o_pane.input_text += c;
			
			Start.o_pane.buttons[0].text = Start.o_pane.input_text;
			
			// System.out.println(Start.o_pane.buttons[0].text);
			
			// System.out.println("TYPED: " + e.getKeyCode() + " " + e.getKeyChar());
		});
	}

	public static Vector2 mouse_pos() {
		UI.current_mouse_pos();
		Vector2 temp = new Vector2(UI.xmouse.get(0), UI.ymouse.get(0));
		return convert_mouse_pos(temp, LevelEditor.pos);
	}
	
	public static Vector2 convert_mouse_pos(Vector2 in, Vector2 pos) {
		return new Vector2(pos.x + (in.x - Start.mode.width() / 2) / Camera.pixel_size, pos.y + (Start.mode.height() / 2 - in.y) / Camera.pixel_size);
	}
	
	public static double dist(Vector2 a, Vector2 b) {
		return Vector2.dist(a, b);
	}
}
