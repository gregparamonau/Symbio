package Rendering;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import javax.imageio.ImageIO;

import Logic.Vector2;
import Logic.Collision.Rectangle;
import Main.Start;

public class Animation {
	public static ArrayList<Animation> perm_anims = new ArrayList<>();
	public static ArrayList<Animation> temp_anims = new ArrayList<>();
	
	// static BufferedImage[][] global_sprites = new BufferedImage[0][2];
	static Map<String, Integer[]> anim_dict = new HashMap<>();
	static Map<String, Float[]> anim_dict_props = new HashMap<>();

	static Map<Integer, String> location_dict = new HashMap<>();
	
	//index 0 for normal anim, index 1 for flipped anim
	
	public int tex_id;
	// public int index_start;
	public int counter = -1, frame = 0;
	Vector2 pos;
	String file_name;
	public boolean repeating = false, ended = false, persistent = false;
	int frequency, length, frame_w, frame_h;
	float init_offset, frame_offset;
	public int id;
	
	//TODO, instead of having a bajillion of the same animation, 
	//load the animation sprites into one array, and let every 
	//Animation object reference this global sprite array through indices.
	
	//this reduces ram usage
	//also allows for easier animation control
	//clear this array every time we go to a new room.
	//particle effects can thus also have animations attached
	//to them without needing a lot of memory
	
	
	// public Animation(String file, Vector2 pos, boolean create_flip, boolean persistent) {
	public Animation(String file, Vector2 pos, boolean persistent) {
		this.pos = pos;
		this.persistent = persistent;
		this.file_name = file;
		try {
			if (anim_dict.containsKey(file)) {
				Integer[] temparr = anim_dict.get(file);
				this.tex_id = temparr[0];
				this.length = temparr[1];
				this.frequency = temparr[2];
				this.frame_w = temparr[3];
				this.frame_h = temparr[4];
				this.repeating = temparr[5] == 1;

				Float[] temparr2 = anim_dict_props.get(file);
				this.init_offset = temparr2[0];
				this.frame_offset = temparr2[1];
				
				if (persistent) perm_anims.add(this);
				else temp_anims.add(this);
				return;
			}
			BufferedImage temp = ImageIO.read(getClass().getResource(file));

			this.tex_id = Start.cam.gpu.load_texture(temp, false);
			
			//first column of sprite sheet contains info about frequency, and length of an animation.
			this.length = temp.getRGB(0, 0) & 16777215; // 00000000_11111111_11111111_11111111
			this.frequency = temp.getRGB(0, 1) & 16777215;
			this.repeating = temp.getRGB(0, 2) == Color.white.getRGB();
			
			// this.index_start = global_sprites.length;
			this.frame_w = (temp.getWidth() - 1) / this.length;
			this.frame_h = temp.getHeight();

			this.init_offset = 1.0f / temp.getWidth();
			this.frame_offset = (float)(temp.getWidth() - 1) / this.length / temp.getWidth();
			
			if (!anim_dict.containsKey(file)) {
				anim_dict.put(file, new Integer[] {this.tex_id, this.length, this.frequency, this.frame_w, this.frame_h, this.repeating ? 1 : 0});
				anim_dict_props.put(file, new Float[] {this.init_offset, this.frame_offset}); //initial offset
				location_dict.put(this.tex_id, file);

				if (persistent) perm_anims.add(this);
				else temp_anims.add(this);
			}
			
			
			// System.out.println("L: " + this.length + " F: " + this.frequency + " R: " + this.repeating);
			
			// BufferedImage[][] barr = new BufferedImage[this.length][2];
			// for (int x = 0; x<this.length; x++) {
			// 	barr[x][0] = temp.getSubimage(x * temp.getWidth() / this.length + 1, 0, (temp.getWidth() - 1) / this.length, temp.getHeight());
			// 	if (create_flip) barr[x][1] = Utility.flip(barr[x][0], false, true);
			// }
			
			// this.add_animation(barr);
			
		
		}catch(IOException e) {
			e.printStackTrace();
		}
	}
	public void start() {
		this.counter = 0;
		//add_new_animation(this);
	}
	public void play(boolean play_pos, Vector2 loc, boolean flipv, double xin, double yin) {
		if (this.counter == -1 || this.ended) return;
		new Rectangle(this.pos.x * (play_pos ? 0 : 1) + loc.x * (play_pos ? 1 : 0), this.pos.y * (play_pos ? 0 : 1) + loc.y * (play_pos ? 1 : 0), this.frame_w, this.frame_h)
		.draw_with_sprite(this.tex_id, xin, yin, this.init_offset + (this.frame + (flipv ? 1 : 0)) * this.frame_offset, 0, this.init_offset + (this.frame + (flipv ? 0 : 1)) * this.frame_offset, 1);
			// global_sprites[this.frame + this.index_start][(flipv? 1 : 0)]);
		
		if (!this.repeating && (this.counter + 1 >= this.length * this.frequency || this.frame >= this.length)) {
			this.ended = true;
			return;
			//this.end();
		}
		
		this.counter = (this.counter + 1) % (this.length * this.frequency);
		this.frame = this.counter / this.frequency;

	}
	public void end() {
		//kill_animation(this);
	}
	public void restart() {
		this.counter = 0;
		this.frame = 0;
		this.ended = false;
	}
	public boolean interrupt() {
	    if (this.ended) return true;
	    if (this.counter % this.length == 0) return true;
	    return false;
	}
	
	// public void add_animation(BufferedImage[][] in) {
	// 	BufferedImage[][] out = new BufferedImage[global_sprites.length + in.length][2];
		
	// 	System.arraycopy(global_sprites, 0, out, 0, global_sprites.length);
	// 	System.arraycopy(in, 0, out, global_sprites.length, in.length);
		
	// 	global_sprites = out;
	// }

	public static void clear_anim(int tex_id) {
		String file_name = location_dict.get(tex_id);
		anim_dict.remove(file_name);
		anim_dict_props.remove(file_name);
		location_dict.remove(tex_id);
		Start.cam.gpu.delete_texture(tex_id);
	}
	
	public static void clear_anims() {
		//remove tex_id from anims
		//another loop that does same thing id not in anim_dict then remove from aim_dict_props or wtv.
		temp_anims.removeIf(anim -> {
			clear_anim(anim.tex_id);
			return true;
		});
	}
	public String toString() {
		return "FILE: " + this.file_name + " START: " + this.tex_id;
	}

}
