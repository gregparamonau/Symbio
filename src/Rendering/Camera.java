package Rendering;

import java.awt.Color;
import java.awt.image.BufferedImage;

import javax.imageio.ImageIO;

import GameObject.Objects.SBTerrain;
import Logic.Vector2;
import Logic.Collision.Line;
import Logic.Collision.Rectangle;
import Logic.Utilities.Utility;
import Main.Game;
import Main.Start;
import Player.Player;

public class Camera {
	public GPU gpu;

	public Rectangle bounds = new Rectangle();
	public Vector2 pos = new Vector2(), last_pos = new Vector2();
	int max_x, min_x, max_y, min_y;
	public int back_id;
	public int[] parallax_id = new int[3];

	public int back_w, back_h;
	public int [] parw = new int[3], parh = new int[3];
	
	//HUD
	public static final String health_sprite_name = "/player_textures/health_bolt.png";
	public static Vector2 HUD_offset;
	public Animation health_sprite;
	
	public static final double pixel_size_game = 5, pixel_size_edit = 5;
	
	public static final int tile_size = 8;
	public static double pixel_size = pixel_size_game;
	public static int pixel_height = 160;
	
	public int screen_shake_count = 0;
	public static int screen_shake_strength = 1;
	public Vector2 screen_shake_dir;
	
	public static int res_width, res_height;
	
	public Camera() {}
	public Camera(double a, double b) {
		this.pos.set(new Vector2(a, b));

		this.bounds.pos = this.pos; //connect together.
	}
	
	public void draw_view(double delta_time) {
		Start.cam.gpu.set_camera(Start.cam.pos.x, Start.cam.pos.y);

		long a = System.nanoTime();

		this.draw_background();
		//this.draw_grid(g);
		
		for (int x = 0; x<Game.current_room.objects.length; x++) if (Game.current_room.objects[x] instanceof SBTerrain) Game.current_room.objects[x].draw_object(this.pos.x, this.pos.y, "game");
		
		Game.player.render.draw_player(this.pos.x, this.pos.y);
		
		for (int x = 0; x<Game.current_room.enemies.length; x++) Game.current_room.enemies[x].draw_enemy(this.pos.x, this.pos.y);
		
		for (int x = 0; x<Game.current_room.objects.length; x++) {
			if (Game.current_room.objects[x] instanceof SBTerrain) continue;
			Game.current_room.objects[x].draw_object(this.pos.x, this.pos.y, "game");
		}

		Text.draw_string(this.pos.x, this.pos.y, "game", "DT: " + delta_time, new Rectangle(Game.player.pos.x + 80, Game.player.pos.y + 60, 40, 10), 0);
		
		
		if (Game.debug_mode) {
			for (int x = 0; x<Game.current_room.objects.length; x++) Game.current_room.objects[x].draw_border(Color.magenta, this.pos.x, this.pos.y);
			new Vector2(Game.player.combat.respawn_point).draw_node(this.pos.x, this.pos.y, Color.green);
			
			new Line(Game.player.pos, Vector2.add(Game.player.pos, Vector2.mult(Game.player.vel, 5))).draw_line(Color.red, this.pos.x, this.pos.y, false);
			new Line(Game.player.pos, Vector2.add(Game.player.pos, Vector2.mult(Game.player.momentum, 5))).draw_line(Color.green, this.pos.x, this.pos.y, false);
			new Line(Game.player.pos, Vector2.add(Vector2.add(Game.player.pos, Vector2.mult(Game.player.momentum, 5)), Vector2.mult(Game.player.vel, 5))).draw_line(Color.blue, this.pos.x, this.pos.y, false);
			
			Game.player.draw_border(Color.magenta, this.pos.x, this.pos.y);
			
			draw_debug_menu(delta_time, Game.player);

		}
		
		// this.draw_animations(g);
		
		this.draw_HUD();		
		
		long b = System.nanoTime();
		
		//System.out.println("dv: " + (double)(b-a) / 1000000);

	}
	public void draw_background() {
		
		//rework parallax please, to include sprites and background objects, not just tiling background
		new Rectangle(this.pos.x, this.pos.y, back_w, back_h).draw_with_sprite(back_id, this.pos.x, this.pos.y, 0, 0, 1, 1);
		for (int x = 0; x<this.parallax_id.length; x++) {
			Rectangle temp = new Rectangle(this.pos.x * (1 - 0.05 * (x + 1)), this.pos.y * (1 - 0.025 * (x + 1)) - this.back_h/2 + this.parh[x]/2, this.parw[x], this.parh[x]);
			
			while (Math.abs(temp.pos.x - this.pos.x) > temp.width / 2) 
				temp.pos.x += Utility.sign(this.pos.x - temp.pos.x) * this.parw[x];
			
			temp.draw_with_sprite(this.parallax_id[x], this.pos.x, this.pos.y, 0, 0, 1, 1);
			
			temp.pos.x += Utility.sign(this.pos.x - temp.pos.x) * this.parw[x];
			
			temp.draw_with_sprite(this.parallax_id[x], this.pos.x, this.pos.y, 0, 0, 1, 1);
		}
	}
	// public void draw_animations(Graphics g) {
	// 	for (Animation anim: Animation.perm_anims) {
	// 		anim.play(false, Vector2.zero, false, this.pos.x, this.pos.y);
	// 	}

	// 	for (Animation anim: Animation.temp_anims) {
	// 		anim.play(false, Vector2.zero, false, this.pos.x, this.pos.y);
	// 	}
	// }
	public void draw_HUD() {
		for (int x = 0; x<Game.player.combat.health; x++) {
			
			this.health_sprite.play(true, new Vector2(HUD_offset.x + this.pos.x + (x * 2 + 1) * tile_size, HUD_offset.y + this.pos.y - tile_size), false, this.pos.x, this.pos.y);
		}
	}
	// public void draw_grid(Graphics g) {
	// 	g.setColor(Color.black);
	// 	for (int x = -1; x<Start.pane.getWidth()/this.back.getWidth(Start.pane) + 2; x++) {
	// 		for (int y = -1; y<Start.pane.getHeight()/this.back.getHeight(Start.pane) + 1; y++) {
	// 			g.drawImage(this.back, (int)(x * this.back.getWidth(Start.pane) - this.pos.x % this.back.getWidth(Start.pane)), (int)(y * this.back.getHeight(Start.pane) + this.pos.y % this.back.getHeight(Start.pane)), Start.pane);
	// 		}
	// 	}
	// }
	public void draw_debug_menu(double delta_time, Player in) {
		int width = 12;
		
		Text.draw_string(this.pos.x, this.pos.y, "game", "Position: " + in.pos.round(2), new Rectangle(this.pos.x + width + 75, this.pos.y + width, 150, width), 1);
		Text.draw_string(this.pos.x, this.pos.y, "game", "Velocity: " + in.vel.round(3), new Rectangle(this.pos.x + width + 75, this.pos.y + width * 2, 150, width), 1);
		Text.draw_string(this.pos.x, this.pos.y, "game", "Momentum: " + in.momentum.round(3), new Rectangle(this.pos.x + width + 75, this.pos.y + width * 3, 150, width), 1);
		Text.draw_string(this.pos.x, this.pos.y, "game", "OBJECT ID: " + in.object_intersect_id, new Rectangle(this.pos.x + width + 75, this.pos.y + width * 4, 150, width), 1);
		Text.draw_string(this.pos.x, this.pos.y, "game", "Game Speed: " + Game.speed_mult, new Rectangle(this.pos.x + width + 75, this.pos.y + width * 5, 150, width), 1);
		
	}
	public void recalculate_bounds() {
		
		this.min_x = (int)(Game.current_room.pos.x - Game.current_room.width / 2 + tile_size);
		this.max_x = (int)(Game.current_room.pos.x + Game.current_room.width / 2 - tile_size);
		this.min_y = (int)(Game.current_room.pos.y - Game.current_room.height / 2 + tile_size);
		this.max_y = (int)(Game.current_room.pos.y + Game.current_room.height / 2 - tile_size);
	}
	public void get_screen() {
		this.bounds.width = res_width;
		this.bounds.height = res_height;
	}
	public void move() {
		//instead of using arctan (which is relatively expensive to compute, try x / (1+x) or better yet (x / (1+x))^3, 
		//which are the same general shape, but more cost-efficietn
		//i'll keep arctan for now, since its doing a good job
		double lx = 2 / Math.PI * Math.atan(Math.abs(this.pos.x - Game.player.pos.x) / res_width * 2);
		double ly = 2 / Math.PI * Math.atan(Math.abs(this.pos.y - Game.player.pos.y) / res_height * 2);
		

		this.pos.x = Utility.clamp(lx * Game.player.pos.x + (1 - lx) * this.pos.x, this.min_x + res_width / 2, this.max_x - res_width / 2);
		this.pos.y = Utility.clamp(ly * Game.player.pos.y + (1 - ly) * this.pos.y, this.min_y + res_height / 2, this.max_y - res_height / 2);
		
		//this.pos.x = (int)Utility.clamp(Utility.move_toward(this.pos.x, Game.player.pos.x, (int)Utility.clamp(Math.abs(this.pos.x - (Game.player.pos.x))/10, 1, 100000)), this.min_x + Start.pane.getWidth() / 2 / Camera.pixel_size, this.max_x - Start.pane.getWidth() / 2 / Camera.pixel_size);
		//this.pos.y = (int)Utility.clamp(Utility.move_toward(this.pos.y, Game.player.pos.y, (int)Utility.clamp(Math.abs(this.pos.y - Game.player.pos.y)/10, 1, 100000)), this.min_y + Start.pane.getHeight() / 2 / Camera.pixel_size, this.max_y - Start.pane.getHeight() / 2 / Camera.pixel_size);

		
		if (this.max_x - this.min_x < res_width) this.pos.x = (this.max_x + this.min_x)/2;
		if (this.max_y - this.min_y < res_height) this.pos.y = (this.max_y + this.min_y)/2;
		if (this.screen_shake_count > 0) this.screen_shake(new Vector2(0, 0));
	}
	public void screen_shake(Vector2 in) {
		
		if (this.screen_shake_count == 0) {
			this.screen_shake_count = 10;
			this.screen_shake_dir = new Vector2(in);
		}
		else {
			this.pos.x += (Math.random() * screen_shake_strength * 2 - screen_shake_strength) * this.screen_shake_dir.x;
			this.pos.y += (Math.random() * screen_shake_strength * 2 - screen_shake_strength) * this.screen_shake_dir.y;
			this.screen_shake_count--;
		}
	}
	
	//RENDER
	public void start_sprite() {
		try {
			//inefficient since does an extra for loop over all the pixels

			//temp images
			BufferedImage temp_back = ImageIO.read(getClass().getResource("/extra_textures/background.png"));
			BufferedImage[] temp_parallax = {
				ImageIO.read(getClass().getResource("/extra_textures/parallax_0.png")),
				ImageIO.read(getClass().getResource("/extra_textures/parallax_1.png")),
				ImageIO.read(getClass().getResource("/extra_textures/parallax_2.png"))
			};

			back_w = temp_back.getWidth(); back_h = temp_back.getHeight();
			for (int x = 0; x<3; x++) {
				parw[x] = temp_parallax[x].getWidth();
				parh[x] = temp_parallax[x].getHeight();
			}


			this.back_id = this.gpu.load_texture(temp_back, false);
			this.parallax_id[0] = this.gpu.load_texture(temp_parallax[0], false);
			this.parallax_id[1] = this.gpu.load_texture(temp_parallax[1], false);
			this.parallax_id[2] = this.gpu.load_texture(temp_parallax[2], false);
			
			this.health_sprite = new Animation(health_sprite_name, this.pos, true, true);
			this.health_sprite.start();
			//System.out.println("BW: " + this.back.getWidth() + " BH: " + this.back.getHeight());
			//System.exit(0);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
}
