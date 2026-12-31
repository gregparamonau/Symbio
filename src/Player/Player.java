package Player;

import Logic.Vector2;
import Logic.Collision.Rectangle;

public class Player extends Rectangle{
	//TODO:
	//CLASS AS A SUPER CLASS TO ALL PLAYER SUB_CLASSES
	//HANDLES PLAYER INPUT
	//HANDLES OTHER GENERAL THINGS
	
	public PlayerMovement movement;
	public PlayerCollision collider;
	public PlayerCombat combat;
	public PlayerInput input;
	public PlayerRender render;
	
	public Vector2 last_pos = new Vector2(0, 0);
	public Vector2 last_move = new Vector2(0, 0);
	
	//unlocked abilities
	public boolean dash_unlock = true, diag_dash_unlock = true, wall_jump_unlock = false, slash_unlock = true, grab_unlock = true;
	
	//physics
	public Vector2 vel = new Vector2(0, 0);
	public Vector2 momentum = new Vector2(0, 0);
	
	public double mass = 3;
	
	
	//extra bs
	public int object_intersect_id = -1;
	
	
	//CONSTRUCTORS
	public Player() {
		
		this.pos = new Vector2(0, 0);
		this.width = PlayerCollision.width_save;
		this.height = PlayerCollision.height_save;
		
		this.collider = new PlayerCollision(this);
		this.movement = new PlayerMovement(this);
		this.combat = new PlayerCombat(this);
		this.input = new PlayerInput(this);
		this.render = new PlayerRender(this);
	}
	//HOOK of GAME: Rooms change shape/size/stretch/etc
	//Muscles: stretch/contract how muscles do
	//lungs: expand away from center of room
	//heart: pulse?
	//intestine: poo moves through the intestines (water too?)
	//stomach: compresses & acid levels rise
	//MOVEMENT 
	public void update() {
		
		this.last_move.set(Vector2.sub(this.pos, this.last_pos));
		
		this.input.update();
		
		this.movement.update();
		
		this.combat.update();
		
		this.collider.update();
		
		//this.object_intersect_id = -1;
		
		this.last_pos = new Vector2(this.pos);
	}
	
	
	//LOGIC METHODS (BASICS)
	
	//These might fit better in '
	public void set_position(double x, double y) {
		this.pos.x = x;
		this.pos.y = y;
	}
}
