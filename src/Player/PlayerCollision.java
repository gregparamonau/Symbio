package Player;

import GameObject.GameObject;
import Logic.Vector2;
import Logic.Collision.Rectangle;
import Logic.Softbody.SoftBody;
import Logic.Utilities.Utility;
import Main.Game;

public class PlayerCollision {
	Player player;
	public static final int squash_death_threshold = 4; //collision
	
	public static final int width_save = 4, height_save = 12;
	
	public boolean col_left, col_right, col_up, col_down, col;
	
	public int frames_grounded = 0, frames_on_wall = 0;
	public int ground_coyote = 0, wall_coyote = 0;
	public static final int coyote_max = 8;

	//wall jump dir
	public int last_wall_dir = -1;

	public static final double floor_limit = 0.6; //collision.
	
	
	public PlayerCollision(Player in) {
		this.player = in;
	}
	
	public void update() {
		this.col_left = this.col_right = this.col_up = this.col_down = false;
		this.player.object_intersect_id = -1;
		
		//player's box, 0.3px bigger on every side
		Rectangle near = new Rectangle(this.player.pos.x, this.player.pos.y, this.player.width + 0.6, this.player.height + 0.6);
		
		for (GameObject obj: Game.current_room.objects) {
			if (obj.solid || obj.sb != null) obj.contact_normal(near);
		}
		
		this.col = this.col_left || this.col_right || this.col_up || this.col_down;
		
		this.update_counters();
	}

	public void add_contact(Vector2 n, int id) {
		if (n.y > floor_limit) {
			this.col_down = true;
			this.player.object_intersect_id = id;
		}
		else if (n.y < -floor_limit) this.col_up = true;
		else if (n.x > 0) this.col_left = true;
		else if (n.x < 0) this.col_right = true;
	}
	
	public void update_counters() {
		//grounded coutners
		if (this.col_down) this.frames_grounded ++;
		else this.frames_grounded = 0;
		
		if (this.col_left || this.col_right) this.frames_on_wall ++;
		else this.frames_on_wall = 0;
		
		//coyotes
		if (this.col_down) this.ground_coyote = coyote_max;
		else if (this.ground_coyote > 0) this.ground_coyote--;
		
		if (!this.col_up && (this.col_left || this.col_right)) this.wall_coyote = coyote_max;
		else if (this.wall_coyote > 0) this.wall_coyote--;

		//additional
		if (this.frames_on_wall > 0) this.last_wall_dir = this.col_left ? -1 : 1;
		else if (this.wall_coyote == 0) this.last_wall_dir = -this.player.input.last_dir;
		
	}

	public void move(Vector2 in) {
		long a = System.nanoTime();
		
		if (this.inside_object()) {
			this.player.combat.hazard_respawn(true);
			return;
		}
		else this.displace(0);
		//to allign everything with edges, to make sure player able to move everywhere
		//for 'y' axis
		if (in.y != 0) {
			for (int y = 0; y<Math.abs(in.y) * 5; y++) {
				this.player.pos.y += Utility.sign(in.y) * 0.2;
				if (this.collide(new Vector2(0, 0), false)) {
					if (!this.collide(new Vector2(0.2, 0), false) && Utility.sign(in.x) != 1) {
						this.player.pos.x += 0.2;
						continue;
					}
					if (!this.collide(new Vector2(-0.2, 0), false) && Utility.sign(in.x) != -1) {
						this.player.pos.x += -0.2;
						continue;
					}
					this.player.pos.y -= Utility.sign(in.y) * 0.2;
					break;
				}
			}
		}
		//for 'x' axis
		if (in.x != 0) {
			for (int x = 0; x<Math.abs(in.x) * 5; x++) {
				this.player.pos.x += Utility.sign(in.x) * 0.2;
				if (this.collide(new Vector2(0, 0), false)) {
					if (!this.collide(new Vector2(0, 0.2), false)) {
						this.player.pos.y += 0.2;
						continue;
					}
					this.player.pos.x -= Utility.sign(in.x) * 0.2;
					break;
				}
				//TODO: DONT FORGET TO PUT THIS BACK
				if (this.collide(new Vector2(0, -0.6), false) && !(this.player.movement.dash_counter > 0)) {
					for (int y = 0; y<3; y++) {
						if (!this.collide(new Vector2(0, -0.2), false)) {
							this.player.pos.y += -0.2;
						}
					}
				}
			}
		}
		
		long b = System.nanoTime();
		
		//System.out.println("MOVE_TIME: " + (double)(b-a) / 1_000_000);
	}
	
	public void displace(int direction) {
		Vector2 final_disp = new Vector2();
		int count = 0;
		for (int x = 0; x<Game.current_room.objects.length; x++) {
			Vector2 new_disp = Game.current_room.objects[x].displace_entity(this.player, direction);
			if (new_disp.equals(Vector2.zero)) continue;
			
			count++;
			final_disp.add(new_disp);
			/*if (Utility.sign(final_disp.x) != Utility.sign(new_disp.x) || Utility.sign(final_disp.y) != Utility.sign(new_disp.y)) {
				this.player.combat.hazard_respawn(true);
				break;
			}*/
			
			//final_disp.max_mag(new_disp);
		}
		if (count == 0) return;
		
		final_disp.mult(1.0 / count);
		this.player.pos.add(final_disp);
	}
	
	//COLLISION
	public boolean collide(Vector2 move, boolean find_collide) {
		this.player.object_intersect_id = -1;
		//System.out.println("START");
		for (int x = 0; x<Game.current_room.objects.length; x++) {
			boolean sb = Game.current_room.objects[x].sb != null;
			if (!Game.current_room.objects[x].solid && !(sb && find_collide)) continue;
			
			//System.out.println("	COLLIDE_CHECK_393: " + Game.current_room.objects[x].toString());
			//this fix is necessary for softbody proper collisions.
			if (Game.current_room.objects[x].collide_with(new Rectangle(this.player.pos.x + move.x * (sb ? 6 : 1), this.player.pos.y + move.y * (sb ? 6 : 1), this.player.width, this.player.height), false)) {
				if (find_collide) this.player.object_intersect_id = x;
				return true;
			}
		}

		// let every gameobject handle its own collisitions through a col() method, this also sets the player's 
		// col flags themselves, instead of delegating that to the return of this function.
		// for rectangles, can do the regular collision using move.
		// for softbodies, do the move,
		// for circles and Beziers, get normal (pos) method, and then get angle from vertical.
		return false;
	}
	
	public boolean inside_object() {
		for (GameObject obj: Game.current_room.objects) {
			if (!obj.solid || !Rectangle.intersect(obj, this.player)) continue;
			Rectangle temp = Rectangle.intersect_area(obj, this.player);
			if (Math.min(temp.width, temp.height) > squash_death_threshold) return true;
		}
		return false;
	}
	public boolean object_action() {
		boolean out = false;
		
		for (int x = 0; x<Game.current_room.objects.length; x++) {
			if (Game.current_room.objects[x].collide_with(new Rectangle(this.player.pos.x, this.player.pos.y, this.player.width + 2, this.player.height + 2), true)) {
				Game.current_room.objects[x].collision_action();
				out = true;
			}
		}
		return out;
	}
	
	public void enemy_action() {
		for (int x = 0; x<Game.current_room.enemies.length;x ++) {
			Game.current_room.enemies[x].collision_action();
		}
	}
}
