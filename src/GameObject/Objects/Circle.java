package GameObject.Objects;

import java.awt.Color;
import java.awt.Graphics;

import GameObject.GameObject;
import Logic.Vector2;
import Logic.Collision.Line;
import Logic.Collision.Rectangle;
import Logic.Utilities.Utility;
import Main.Game;

public class Circle extends GameObject{
	public static int default_radius = 3;
	protected double radius;
	public static Color fill_save = new Color(119, 186, 153);
	
	
	
	public Circle() {}
	
	public Circle(double a, double b, double c, double d, String sprite, int id) {
		this.pos = new Vector2(a, b);
		
		this.radius = c;
		
		this.object_handle = (int)d;
		
		this.width = this.radius * 2;
		this.height = this.radius * 2;
		
		this.id = id;
		
		this.sliceable = false;
		
		this.solid = true;
		
		this.sprite_name = sprite;
		
		this.displaceable = false;
		
		this.fill = fill_save;
		
		this.terrain = true;
		this.start_nodes();
		

	}
	
	public void start() {
		this.pol = this.get_pol();
	}
	
	public static GameObject get_obj(String [] in, int id) {
		return new Circle(Double.parseDouble(in[1]), Double.parseDouble(in[2]), Double.parseDouble(in[3]), Double.parseDouble(in[4]), in[5], id);
	}
	
	//whether you are physically colliding with the platform
	public boolean collide_with(Rectangle in, boolean col_action) {
		return Rectangle.intersect_circle(in, this.pos, this.radius);
	}
	
	
	
	public Vector2 displace_entity(Rectangle in, int direction) {
		if (!Rectangle.intersect_circle(in, this.pos, this.radius)) return Vector2.zero;
		
		Vector2 clamp = new Vector2(Utility.clamp(this.pos.x, in.pos.x - in.width / 2, in.pos.x + in.width / 2), Utility.clamp(this.pos.y, in.pos.y - in.height / 2, in.pos.y + in.height  / 2));
		
		Vector2 dist = Vector2.sub(clamp, this.pos);
		
		Vector2 offset = Vector2.sub(Vector2.scale_to_length(dist, this.radius), dist);
		
		return offset;
		//in.pos.add(offset);
	}
	
	//graphics & rendering
	@Override
	public void draw_object(double xin, double yin, String location) {
		if (location.equals("edit")) {
			this.draw(xin, yin, false);
			this.draw_border(Color.magenta, xin, yin);
			this.draw_nodes(xin, yin);
			//this.nodes[0].draw_node(g, pane, xin, yin, location, Color.magenta);
			//this.nodes[1].draw_node(g, pane, xin, yin, location, Color.magenta);
		}
		if (location.equals("game")) {
			//this.draw(g, pane, xin, yin, location);
			this.draw_tex(xin, yin);
			if (Game.debug_mode) this.draw_border(Color.magenta, xin, yin);
		}
	}

	public void contact_normal(Rectangle in) {
		if (!this.collide_with(in, false)) return;
		Game.player.collider.add_contact(Vector2.sub(in.clamp_within(this.pos), this.pos).norm(), this.id);
	}
	
	public void draw_blank_object(Graphics g, Rectangle bounds) {
		Vector2 temp_pos = new Vector2(
					this.pos.x - bounds.pos.x + bounds.width / 2,
					bounds.height / 2 - this.pos.y + bounds.pos.y
				);
		
		g.fillOval((int)(temp_pos.x - this.width / 2), (int)(temp_pos.y - this.height / 2), (int)this.width, (int)this.height);
	}
	
	@Override
	public void draw(double xin, double yin, boolean draw_nodes) {	
		// g.setColor(this.fill);
		// g.fillOval((int)(Vector2.converted_pos(this.pos, xin, yin).x - this.radius), (int)(Vector2.converted_pos(this.pos, xin, yin).y - this.radius), (int)(this.radius * 2), (int)(this.radius * 2));
	}
	@Override
	public void draw_border(Color col, double xin, double yin) {
		int N = 16;
		Vector2 prev = new Vector2(this.pos.x + this.radius, this.pos.y);
		for (int x = 0; x<N; x++) {
			double theta = 2 * Math.PI / N * x;
			Vector2 temp = new Vector2(Math.cos(theta) * this.radius + this.pos.x, Math.sin(theta) * this.radius + this.pos.y);
			new Line(prev, temp).draw_line(col, xin, yin, false);
			prev.set(temp);
		}
		new Line(prev, new Vector2(this.pos.x + this.radius, this.pos.y)).draw_line(col, xin, yin, false);
		// g.setColor(Color.magenta);
		// g.drawOval((int)(Vector2.converted_pos(this.pos, xin, yin).x - this.radius), (int)(Vector2.converted_pos(this.pos, xin, yin).y - this.radius), (int)(this.radius * 2), (int)(this.radius * 2));
	}
	
	public void scale(double in) {
		this.pos = Vector2.mult(this.pos, in);
		this.radius *= in;
		this.width *= in;
		this.height *= in;
		this.nodes[0] = Vector2.mult(this.nodes[0], in);
		this.nodes[1] = Vector2.mult(this.nodes[1], in);
	}
	
	//basic
	
	//level editor stuff
}
