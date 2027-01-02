package Enemies.Enemies;

import java.awt.Color;
import java.util.HashMap;
import java.util.Map;

import Enemies.Enemy;
import Logic.Vector2;
import Logic.Control.FSM;
import Logic.Control.State;

public class Scuttler extends Enemy{
	static HashMap<String, String> anims = new HashMap<>(Map.of(
		"idle", "/enemy_textures/scuttler.png"
	));


	public static final double velx = 0.6; //subject to change
	
	
	int dir = 1;
	
	public Color fill = Color.cyan;

	public Scuttler(double a, double b) {
		super(a, b, 16, 10, 2000, anims);
		this.init();
	}

	@Override
	public void start_fsm() {
		this.fsm = new FSM();

		//only one state for this hobo
		this.fsm.add(new State("idle") {
			@Override
			public void update() {
				Vector2 temp = new Vector2(dir * velx, 0);
				if (Scuttler.this.collide(Vector2.add(temp, new Vector2(0, 3))) || (!Scuttler.this.collide(Vector2.add(temp, new Vector2(Scuttler.this.dir * Scuttler.this.width, -6))) && Scuttler.this.collide(new Vector2(0, -1.2)))) {
					Scuttler.this.dir *= -1;
				}

				Scuttler.this.apply_env_forces();
				if (Math.abs(Scuttler.this.vel.x) < velx) Scuttler.this.vel.x = Scuttler.this.dir * velx;
			}
		});

		this.fsm.start("idle");
	}
	
	public void damage_function(Vector2 dir) {
		if (dir.x != 0) this.dir = (int)Math.signum(dir.x);
		return;
	}
	
	@Override
	public void draw_enemy(double xin, double yin) {
		this.anim.play(false, Vector2.zero, this.dir == 1, xin, yin);
	}
	
	public String toString() {
		return "Scuttler " + this.pos.x + " " + this.pos.y + " " + this.width + " " + this.height + " " + this.code;
	}
}
