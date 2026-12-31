package Logic.Collision;

import java.awt.Color;

import LevelEdit.LevelEditor;
import Logic.Vector2;
import Logic.Utilities.Utility;
import Main.Start;
import Rendering.Animation;
import Rendering.Camera;

public class Rectangle {
	public Vector2 pos = new Vector2(0, 0); 
	public double width, height;
	public Color fill = new Color(0, 0, 0, 128);
	public Animation anim;
	
	boolean rotated = false;
	
	public boolean start = true;
	
	public Vector2[] nodes = new Vector2[4];
	public Vector2[] save_nodes = new Vector2[4];	
	
	public Rectangle() {}
	public Rectangle(double a, double b, double c, double d) {
		this.pos = new Vector2(a, b);
		this.width = c;
		this.height = d;
		//this.sprite = new BufferedImage(1, 1, 1);
		this.start_nodes();
	}
	public Rectangle(Rectangle in) {
		this.pos = new Vector2(in.pos);
		this.width = in.width;
		this.height = in.height;
		//this.sprite = new BufferedImage(1, 1, 1);
		this.start_nodes();
	}
	/*public Rectangle(Vector2 node, Vector2 add) {
		this.pos = new Vector2(node.x + add.x, node.y + add.y);
		this.width = 1;
		this.height = 1;
		this.sprite = new BufferedImage(1, 1, 1);
		this.start_nodes();
	}*/
	public Rectangle(Vector2 a, Vector2 b) {
		this.pos = Vector2.mult(Vector2.add(a, b), 0.5);
		
		this.width = Math.abs(a.x - b.x);
		this.height = Math.abs(a.y - b.y);
	}
	//rendering
	public void draw(double xin, double yin, boolean draw_nodes) {

		Vector2[] corns = this.get_corners();
		int[] triags = {0, 1, 2, 2, 3, 0};

		int id = Start.cam.gpu.get_color_id(this.fill);

		Start.cam.gpu.draw_polygon(id, corns, corns, triags);

		if (draw_nodes) {
			this.start_nodes();
			this.draw_border(Color.magenta, xin, yin);
			this.draw_nodes(xin, yin);
		}

	}
	
	public void draw_with_sprite(int tex_id, double xin, double yin, float u0, float v0, float u1, float v1) {
		Start.cam.gpu.draw_sprite(tex_id, this.pos, this.width, this.height, u0, v0, u1, v1);
		
		// Vector2 loc = Vector2.converted_pos(this.pos, xin, yin);
		
		// g.drawImage(draw, (int)Math.floor(loc.x - draw.getWidth() / 2), (int)Math.floor(loc.y - draw.getHeight() / 2), null);
	}
	public void draw_border(Color col, double xin, double yin) {
		Vector2[] corns = this.get_corners();

		new Line(corns[0], corns[1]).draw_line(col, xin, yin, false);
		new Line(corns[1], corns[2]).draw_line(col, xin, yin, false);
		new Line(corns[2], corns[3]).draw_line(col, xin, yin, false);
		new Line(corns[3], corns[0]).draw_line(col, xin, yin, false);
		// g.setColor(Color.magenta);
		
		// Vector2 loc = Vector2.converted_pos(this.pos, xin, yin);
		// g.drawRect((int)(loc.x - this.width / 2), (int)(loc.y - this.height / 2), (int)this.width, (int)this.height);
	}
	public Vector2[] get_corners() {
		return new Vector2[] {
			new Vector2(this.pos.x - this.width / 2, this.pos.y + this.height / 2),
			new Vector2(this.pos.x + this.width / 2, this.pos.y + this.height / 2),
			new Vector2(this.pos.x + this.width / 2, this.pos.y - this.height / 2),
			new Vector2(this.pos.x - this.width / 2, this.pos.y - this.height / 2)
		};
	}
	public void draw_nodes(double xpos, double ypos) {
		for (Vector2 temp: this.nodes) temp.draw_node(xpos, ypos, Color.magenta);
	}
	public boolean on_screen(Vector2 cam_pos) {
		return Rectangle.intersect(this, new Rectangle(cam_pos.x, cam_pos.y, Camera.res_width, Camera.res_height));
	}
	
	//logic *important*
	public static boolean intersect(Rectangle a, Rectangle b) {
		return (a.pos.x - a.width/2 < b.pos.x + b.width/2 && a.pos.x + a.width/2 > b.pos.x - b.width/2 && a.pos.y - a.height/2 < b.pos.y + b.height/2 && a.pos.y + a.height/2 > b.pos.y - b.height/2);
	}
	
	public static boolean inside_of(Rectangle a, Rectangle b) {
		//a is inside b
		return (a.pos.x - a.width / 2 > b.pos.x - b.width / 2 && a.pos.x + a.width / 2 < b.pos.x + b.width / 2 && a.pos.y - a.height / 2 > b.pos.y - b.height / 2 && a.pos.y + a.height / 2 < b.pos.y + b.height / 2);
	}
	public static Rectangle intersect_area(Rectangle a, Rectangle b) {
		return new Rectangle((Math.min(a.pos.x + a.width/2, b.pos.x + b.width/2) - Math.max(a.pos.x - a.width/2, b.pos.x - b.width/2))/2, (Math.min(a.pos.y + a.height/2, b.pos.y + b.height/2) - Math.max(a.pos.y - a.height/2, b.pos.y - b.height/2))/2, (int)(Math.min(a.pos.x + a.width/2, b.pos.x + b.width/2) - Math.max(a.pos.x - a.width/2, b.pos.x - b.width/2)), (int)(Math.min(a.pos.y + a.height/2, b.pos.y + b.height/2) - Math.max(a.pos.y - a.height/2, b.pos.y - b.height/2)));
	}
	public static boolean intersect_line(Rectangle in, Vector2 a, Vector2 b) {
		//preliminary checks
		Rectangle temp = new Rectangle((a.x + b.x) / 2, (a.y + b.y) / 2, Math.abs(a.x - b.x), Math.abs(a.y - b.y));
		if (!intersect(in, temp)) return false;
		if (a.x == b.x || a.y == b.y) return intersect(in, temp);
		
		//if (Line.line_intersect(new Line(a, b), new Line(new Vector2(in.pos.x - in.width / 2, in.pos.y + in.height / 2), new Vector2(in.pos.x + in.width / 2, in.pos.y - in.height / 2)))) return true;
		//if (Line.line_intersect(new Line(a, b), new Line(new Vector2(in.pos.x - in.width / 2, in.pos.y - in.height / 2), new Vector2(in.pos.x + in.width / 2, in.pos.y + in.height / 2)))) return true;


		//full on slope detection
		//if (Line.line_intersect(new Line(a, b), new Line(new Vector2(in.pos.x + in.width / 2, in.pos.y - in.height / 2), new Vector2(in.pos.x - in.width / 2, in.pos.y - in.height / 2)))) return true;
		//if (Line.line_intersect(new Line(a, b), new Line(new Vector2(in.pos.x - in.width / 2, in.pos.y + in.height / 2), new Vector2(in.pos.x + in.width / 2, in.pos.y + in.height / 2)))) return true;
		if (Line.line_intersect(new Line(a, b), new Line(new Vector2(in.pos.x - in.width / 2, in.pos.y - in.height / 2), new Vector2(in.pos.x + in.width / 2, in.pos.y + in.height / 2)))) return true;
		if (Line.line_intersect(new Line(a, b), new Line(new Vector2(in.pos.x + in.width / 2, in.pos.y - in.height / 2), new Vector2(in.pos.x - in.width / 2, in.pos.y + in.height / 2)))) return true;
		
		return false;
	}
	public static boolean intersect_circle(Rectangle in, Vector2 center, double radius) {
		Vector2 temp = in.clamp_within(center);
		return Vector2.dist(temp, center) < radius;
	}
	public boolean contains(Vector2 in) {
		return (this.pos.x - this.width / 2 <= in.x) && (this.pos.x + this.width / 2 >= in.x) && (this.pos.y - this.height / 2 <= in.y) && (this.pos.y + this.height / 2 >= in.y);
	}
	
	public Vector2[] to_polygon() {
		return new Vector2[] {new Vector2(this.pos.x - this.width / 2, this.pos.y - this.height / 2),
				new Vector2(this.pos.x + this.width / 2, this.pos.y - this.height / 2),
				new Vector2(this.pos.x + this.width / 2, this.pos.y + this.height / 2),
				new Vector2(this.pos.x - this.width / 2, this.pos.y + this.height / 2)};
	}
	
	public Vector2 clamp_within(Vector2 in) {
		return new Vector2(Utility.clamp(in.x, this.pos.x - this.width / 2, this.pos.x + this.width / 2), Utility.clamp(in.y, this.pos.y - this.height / 2, this.pos.y + this.height / 2));
	}
	
	public boolean within(Vector2 in) {
		return (this.pos.x - this.width / 2 < in.x && this.pos.x + this.width / 2 > in.x && this.pos.y - this.height / 2 < in.y && this.pos.y + this.height / 2 > in.y);
	}
	public void expand(Rectangle in) {
		double max_x = Math.max(this.pos.x + this.width / 2, in.pos.x + in.width / 2);
		double min_x = Math.min(this.pos.x - this.width / 2, in.pos.x - in.width / 2);
		
		double max_y = Math.max(this.pos.y + this.height / 2, in.pos.y + in.height / 2);
		double min_y = Math.min(this.pos.y - this.height / 2, in.pos.y - in.height / 2);
		
		this.pos.x = (max_x + min_x) / 2;
		this.pos.y = (max_y + min_y) / 2;
		this.width = max_x - min_x;
		this.height = max_y - min_y;
	}
	
	public void expand(Vector2 in) {
		if (this.within(in)) return;
		
		double x_min = Math.min(in.x, this.pos.x - this.width / 2);
		double x_max = Math.max(in.x, this.pos.x + this.width / 2);
		
		double y_min = Math.min(in.y, this.pos.y - this.height / 2);
		double y_max = Math.max(in.y, this.pos.y + this.height / 2);
		
		this.pos = new Vector2((x_max + x_min) / 2, (y_max + y_min) / 2);
		this.width = x_max - x_min;
		this.height = y_max - y_min;
		
		//System.out.println("VEC: " + in + " RECT: " + this);
	}
	
	public double area() {
		return this.width * this.height;
	}
	
	//leveleditor stuff
	//public void update_nodes(Vector2 in, int place, int grid_size)
	//public void move(int grid_size)
	//public void update_dimensions()
	//public void start_nodes()
	//public void scale(double in)
	
	public void update_nodes(Vector2 in, int place, int grid_size) {
		this.nodes[place] = in;
		switch(place) {
		case 0:
			this.nodes[3].x = in.x;
			this.nodes[1].y = in.y;
			break;
		case 1:
			this.nodes[0].y = in.y;
			this.nodes[2].x = in.x;
			break;
		case 2:
			this.nodes[1].x = in.x;
			this.nodes[3].y = in.y;
			break;
		case 3:
			this.nodes[2].y = in.y;
			this.nodes[0].x = in.x;
			break;
		}
		this.clip_nodes(grid_size);
		this.update_dimensions();
	}
	public void move(int grid_size) {
		if (!LevelEditor.mouse_pressed) return;
		
		this.nodes = Vector2.move_arr(this.save_nodes, Vector2.sub(LevelEditor.mouse_pos, LevelEditor.click));
		this.clip_nodes(grid_size);
		
		this.pos = Vector2.mult(Vector2.add(this.nodes[0], this.nodes[2]), 0.5);
	
	}
	public Vector2 outplace_vec(Vector2 in) {
		if (!Rectangle.intersect(this, new Rectangle(in.x, in.y, 0, 0))) return in;
		double outx = this.pos.x + this.width / 2 - in.x > in.x - this.pos.x + this.width / 2 ? this.pos.x - this.width / 2 : this.pos.x + this.width / 2;
		double outy = this.pos.y + this.height / 2 - in.y > in.y - this.pos.y + this.height / 2 ? this.pos.y - this.height / 2 : this.pos.y + this.height / 2;
		
		return new Vector2(outx, outy);
	}
	public void clip_nodes(int grid_size) {
		for (int x = 0; x<this.nodes.length; x++) {
			this.nodes[x].clip_node(grid_size);
		}
	}
	public void update_dimensions() {
		
		
		this.pos.x = (this.nodes[0].x + this.nodes[2].x) / 2;
		this.pos.y = (this.nodes[0].y + this.nodes[2].y) / 2;
		this.width = Math.abs(this.nodes[2].x - this.nodes[0].x);
		this.height = Math.abs(this.nodes[2].y - this.nodes[0].y);
		
	}
	public void start_nodes() {
		if (!start) return;
		Vector2[] temp = {
				new Vector2(this.pos.x - this.width/2, this.pos.y + this.height/2), 
				new Vector2(this.pos.x + this.width/2, this.pos.y + this.height/2),
				new Vector2(this.pos.x + this.width/2, this.pos.y - this.height/2),
				new Vector2(this.pos.x - this.width/2, this.pos.y - this.height/2)
		};
		//System.out.println("rect " + this.nodes.length);
		this.nodes = temp;
		start = false;
	}
	public void scale(double in) {
		this.pos = Vector2.mult(this.pos, in);
		this.width *= in;
		this.height *= in;
		if (this.nodes[0] != null) for (int x = 0; x<this.nodes.length; x++) this.nodes[x] = Vector2.mult(this.nodes[x], in);
	}
	
	public Polygon get_pol() {
		Polygon out = new Polygon(new Vector2[] {
				new Vector2(this.pos.x - this.width / 2, this.pos.y - this.height / 2),
				new Vector2(this.pos.x - this.width / 2, this.pos.y + this.height / 2),
				new Vector2(this.pos.x + this.width / 2, this.pos.y + this.height / 2),
				new Vector2(this.pos.x + this.width / 2, this.pos.y - this.height / 2),
				
		});
		out.get_bounds();
		
		return out;
	}
	public String toString() {
		//return "(" + this.pos.x + ", " + this.pos.y + ")";
		return (int)this.pos.x + " " + (int)this.pos.y + " " + this.width + " " + this.height + " ";
	}
}
