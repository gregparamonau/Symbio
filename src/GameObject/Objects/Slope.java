package GameObject.Objects;

import java.awt.Color;
import java.awt.Graphics;

import GameObject.GameObject;
import Logic.Vector2;
import Logic.Collision.Line;
import Logic.Collision.Polygon;
import Logic.Collision.Rectangle;
import Main.Game;

public class Slope extends GameObject{
	protected Vector2 a, b;
	Vector2 a_offset, b_offset; //level editor
	
	public static Color fill_save = new Color(84, 46, 113);
	
	public Slope() {}
	
	public Slope(Vector2 a, Vector2 b) {
		this.a = a;
		this.b = b;
		
		this.start_nodes();
		this.displaceable = false;
	}
	
	public Slope(double a, double b, double c, double d, double e, String sprite, int id) {
		this.a = new Vector2(a, b);
		this.b = new Vector2(c, d);
		
		this.pos = new Vector2((this.a.x + this.b.x) / 2, (this.a.y + this.b.y) / 2);
		this.width = Math.abs(this.a.x - this.b.x);
		this.height = Math.abs(this.a.y - this.b.y);
		
		this.object_handle = (int)e;
		
		this.id = id;
		
		this.sprite_name = sprite;
								
		this.sliceable = false;
		
		this.vis_solid = true;
		
		this.displaceable = false;
		
		this.fill = fill_save;
		
		this.terrain = true;
		this.start_nodes();
		
	}
	
	public void start() {
		this.pol = this.get_pol();
	}
	
	public static GameObject get_obj(String [] in, int id) {
		return new Slope(Double.parseDouble(in[1]), Double.parseDouble(in[2]), Double.parseDouble(in[3]), Double.parseDouble(in[4]), Double.parseDouble(in[5]), in[6], id);
	}
	
	//whether you are physically colliding with the platform
	public boolean collide_with(Rectangle in, boolean col_action) {
		return Rectangle.intersect_line(in, this.a, this.b);
	}
	public Polygon give_collider() {
		return null;
	}
	public Vector2 displace_entity(Rectangle in, int direction) {
		
		long a = System.nanoTime();
		
		if (!this.collide_with(in, false)) return Vector2.zero;
		//direction: 0 = any, 1 = vertical, 2 = horizontal
		
		return Line.disp_rect(new Line(this.a, this.b), in, direction);
		
		//long b = System.nanoTime();
		
		//System.out.println("SLOPE_TIME: " + (double)(b-a) / 1000000);
		
	}

	public void contact_normal(Rectangle in) {
		this.contact_lines(new Line[] {new Line(this.a, this.b)}, in);
	}
	
	//rendering
	@Override
	public void draw_object(double xin, double yin, String location) {
		//draw_object(Graphics g, JPanel pane, double xin, double yin, String location)
		if (location.equals("edit")) {
			this.draw(xin, yin, true);
			new Line(this.a, this.b).draw_line(Color.magenta, xin, yin, true);
			this.a.draw_node(xin, yin, Color.green);
			this.b.draw_node(xin, yin, Color.red);
		}
		if (location.equals("game")) {
			this.draw_tex(xin, yin);
			if (Game.debug_mode)  {
				new Line(this.a, this.b).draw_line(Color.magenta, xin, yin, true);
				// this.draw_border(g, xin, yin);
			}			
		}
	}
	
	public void draw_blank_object(Graphics g, Rectangle bounds) {
		
		int[] x_poss = {
				(int)(this.a.x - bounds.pos.x + bounds.width / 2),
				(int)(this.b.x - bounds.pos.x + bounds.width / 2),
				(int)(this.b.x - bounds.pos.x + bounds.width / 2),
		};
		int[] y_poss = {
				(int)(bounds.height / 2 - this.a.y + bounds.pos.y),
				(int)(bounds.height / 2 - this.b.y + bounds.pos.y),
				(int)(bounds.height / 2 - this.a.y + bounds.pos.y)
		};
		
		g.fillPolygon(x_poss, y_poss, 3);
	}
	
	public void start_nodes() {
		Vector2[] temp = {this.a, this.b};
		this.nodes = temp;
	}
	public void scale(double in) {
		this.a = Vector2.mult(this.a, in);
		this.b = Vector2.mult(this.b, in);
		
		this.nodes[0] = Vector2.mult(this.nodes[0], in);
		this.nodes[1] = Vector2.mult(this.nodes[1], in);
		
		this.pos = Vector2.mult(this.pos, in);
		this.width *= in;
		this.height *= in;
	}
	
	//basic
	
	//level editor stuff
}
