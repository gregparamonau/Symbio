package Enemies;

import java.awt.Color;
import java.util.HashMap;

import Logic.Vector2;
import Logic.Collision.Rectangle;
import Logic.Control.FSM;
import Main.Game;
import Rendering.Animation;

public class Enemy extends Rectangle{
	public FSM fsm;

	//setup needs
	HashMap<String, String> anims;
	
	public String code;
	public int id;
	public boolean damaged = false;
	public Vector2 vel = new Vector2();
	
	public int health;
	public int damage_cooldown = 0;
	static int damage_cooldown_max = 10;
	public double mass = 1;
	static double ground_drag = 0.5;
	
	public static final int enemy_knowckback = 0, contact_damage = 1, max_fall_speed = -10;
	
	public Enemy() {}
	public Enemy(double a, double b, double c, double d, int health_save, HashMap<String, String> anims) {
		this.pos = new Vector2(a, b);
		this.width = c; this.height = d;

		this.health = health_save;
		this.anims = anims;
	}

	public void init() {
		this.start_fsm();
		this.anim = new Animation(anims.get(this.fsm.current_state.name), this.pos, false);
		this.anim.start();
	}
	
	public void update() {
		if (this.damage_cooldown > 0) this.damage_cooldown--;

		this.fsm.update();

		this.move(this.vel);
	}

	public void start_fsm() {
		//nothing here, but eveyr enemy defines on their own
	}


	//multi-purpose methods from now on

	//movement
	public void move(Vector2 move) {
		int steps = (int)Math.ceil(move.l() / 2);
		for (int x = 0; x < steps; x++) {
			this.pos.add(move._mult(1.0 / steps));
			this.displace();
		}
	}
	public Vector2 displace() {
		for (int x = 0; x<Game.current_room.objects.length; x++) {
			Vector2 disp = Game.current_room.objects[x].displace_entity(this, 0);
			if (disp.x != 0 || disp.y != 0) {
				this.pos.add(disp);
				if (disp.y > Math.abs(disp.x) && this.vel.y < 0) this.vel.y = 0;
				//this.vel.set(new Vector2());
				return disp;
			}
		}
		return Vector2.zero;
	}
	public boolean collide(Vector2 move) {
		for (int x = 0; x<Game.current_room.objects.length; x++) {
			if (!Game.current_room.objects[x].solid && Game.current_room.objects[x].sb == null) continue;
			if (Game.current_room.objects[x].collide_with(new Rectangle(this.pos.x + move.x, this.pos.y + move.y, this.width, this.height), false)) {
				return true;
			}
		}
		return false;
	}

	public void apply_env_forces() {
		//vertical
		this.vel.y -= 0.75;
		if (this.vel.y < max_fall_speed) this.vel.y = max_fall_speed;
		
		//horizontal
		this.vel.x = Math.signum(this.vel.x) * Math.max(0, Math.abs(this.vel.x) - ground_drag);
	}

	//combat
	public boolean damage(int damage, Vector2 dir) {
		if (this.damage_cooldown > 0) return false;
		this.health -= damage;
		this.damage_cooldown = damage_cooldown_max;
		this.damaged = true;
		if (this.health <= 0) this.die();
		this.damage_function(dir);
		this.knockback(dir);
		
		return true;
	}
	public void damage_function(Vector2 dir) {
		
	}
	public void knockback(Vector2 dir) {
		this.vel.set(dir._mult(1.0 / this.mass));
	}
	
	public void die() {
		//play kill animation
		//spawn background object as carcass
		Game.current_room.remove_enemy(this.id);
	}
	
	//should be same for all enemies, will be removed when frame data system gets added
	public void collision_action() {
		if (Rectangle.intersect(this, Game.player)) {
			Game.player.combat.damage(contact_damage, this);
		}
	}
	
	public void draw_enemy(double xin, double yin) {
		if (this.damaged) this.fill = Color.red;
		else this.fill = Color.gray;
		
		this.damaged = false;
		
		this.draw(xin, yin, false);
		Vector2 temp = Vector2.converted_pos(this.pos, xin, yin);
	}
}
