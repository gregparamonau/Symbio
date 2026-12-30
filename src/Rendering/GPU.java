package Rendering;

import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.opengl.GL11.GL_BLEND;
import static org.lwjgl.opengl.GL11.GL_COLOR_BUFFER_BIT;
import static org.lwjgl.opengl.GL11.GL_FLOAT;
import static org.lwjgl.opengl.GL11.GL_NEAREST;
import static org.lwjgl.opengl.GL11.GL_ONE_MINUS_SRC_ALPHA;
import static org.lwjgl.opengl.GL11.GL_RGBA8;
import static org.lwjgl.opengl.GL11.GL_SRC_ALPHA;
import static org.lwjgl.opengl.GL11.GL_TEXTURE_2D;
import static org.lwjgl.opengl.GL11.GL_TEXTURE_MAG_FILTER;
import static org.lwjgl.opengl.GL11.GL_TEXTURE_MIN_FILTER;
import static org.lwjgl.opengl.GL11.GL_TEXTURE_WRAP_S;
import static org.lwjgl.opengl.GL11.GL_TEXTURE_WRAP_T;
import static org.lwjgl.opengl.GL11.GL_TRIANGLES;
import static org.lwjgl.opengl.GL11.GL_UNSIGNED_INT;
import static org.lwjgl.opengl.GL11.glBindTexture;
import static org.lwjgl.opengl.GL11.glBlendFunc;
import static org.lwjgl.opengl.GL11.glClear;
import static org.lwjgl.opengl.GL11.glClearColor;
import static org.lwjgl.opengl.GL11.glDrawElements;
import static org.lwjgl.opengl.GL11.glEnable;
import static org.lwjgl.opengl.GL11.glGenTextures;
import static org.lwjgl.opengl.GL11.glTexImage2D;
import static org.lwjgl.opengl.GL11.glTexParameteri;
import static org.lwjgl.opengl.GL11.glViewport;
import static org.lwjgl.opengl.GL12.GL_BGRA;
import static org.lwjgl.opengl.GL12.GL_CLAMP_TO_EDGE;
import static org.lwjgl.opengl.GL12.GL_UNSIGNED_INT_8_8_8_8_REV;
import static org.lwjgl.opengl.GL15.GL_ARRAY_BUFFER;
import static org.lwjgl.opengl.GL15.GL_DYNAMIC_DRAW;
import static org.lwjgl.opengl.GL15.GL_ELEMENT_ARRAY_BUFFER;
import static org.lwjgl.opengl.GL15.GL_STATIC_DRAW;
import static org.lwjgl.opengl.GL15.glBindBuffer;
import static org.lwjgl.opengl.GL15.glBufferData;
import static org.lwjgl.opengl.GL15.glBufferSubData;
import static org.lwjgl.opengl.GL15.glGenBuffers;
import static org.lwjgl.opengl.GL20.GL_COMPILE_STATUS;
import static org.lwjgl.opengl.GL20.GL_FRAGMENT_SHADER;
import static org.lwjgl.opengl.GL20.GL_LINK_STATUS;
import static org.lwjgl.opengl.GL20.GL_VERTEX_SHADER;
import static org.lwjgl.opengl.GL20.glAttachShader;
import static org.lwjgl.opengl.GL20.glCompileShader;
import static org.lwjgl.opengl.GL20.glCreateProgram;
import static org.lwjgl.opengl.GL20.glCreateShader;
import static org.lwjgl.opengl.GL20.glEnableVertexAttribArray;
import static org.lwjgl.opengl.GL20.glGetProgramInfoLog;
import static org.lwjgl.opengl.GL20.glGetProgrami;
import static org.lwjgl.opengl.GL20.glGetShaderInfoLog;
import static org.lwjgl.opengl.GL20.glGetShaderi;
import static org.lwjgl.opengl.GL20.glLinkProgram;
import static org.lwjgl.opengl.GL20.glShaderSource;
import static org.lwjgl.opengl.GL20.glVertexAttribPointer;
import static org.lwjgl.opengl.GL30.glBindVertexArray;
import static org.lwjgl.opengl.GL30.glGenVertexArrays;
import static org.lwjgl.opengl.GL33.*;

import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.stream.Collectors;

import javax.imageio.ImageIO;
import javax.swing.JPanel;

import org.lwjgl.BufferUtils;
import org.lwjgl.glfw.GLFWErrorCallback;
import org.lwjgl.opengl.GL;

import DataManager.DataManager;
import Logic.Vector2;
import Main.Start;

public class GPU {
    public float camx, camy;

    public int vao, vbo, ebo, shader; //however m
    public int vbo_ind, ebo_ind;
    public ArrayList<DrawCall> calls = new ArrayList<>();
    public ArrayList<Integer> room_tex = new ArrayList<>(); 

    public GPU() {
        this.vao = glGenVertexArrays();
        glBindVertexArray(this.vao);

        this.vbo = glGenBuffers();
        glBindBuffer(GL_ARRAY_BUFFER, this.vbo);
        glBufferData(GL_ARRAY_BUFFER, 10_000L * 4L, GL_DYNAMIC_DRAW); //allocate 2500 vertices for rendering purposes.

         //make layout of floats,
        glVertexAttribPointer(0, 2, GL_FLOAT, false, 16, 0); //location 0
        glEnableVertexAttribArray(0);
        glVertexAttribPointer(1, 2, GL_FLOAT, false, 16, 8); //loction 1
        glEnableVertexAttribArray(1);

        this.ebo = glGenBuffers();
        glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, this.ebo);
        glBufferData(GL_ELEMENT_ARRAY_BUFFER, 9_000L * 4L, GL_DYNAMIC_DRAW); //3000 triangles ish.

        glEnable(GL_BLEND);
        glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);

        this.vbo_ind = this.ebo_ind = 0; //set all to start.

        try {
            this.shader = make_shader(read_file("res/shaders/sprite.vert"), read_file("res/shaders/sprite.frag"));
        }catch(Exception e) {e.printStackTrace();}
    }

    //returns index of tex_ids where the texture was saved;
    public int load_texture(String file, boolean room) throws Exception {
        BufferedImage img = ImageIO.read(GPU.class.getResource(file));

        return load_texture(img, room);
    }

    public int load_texture(BufferedImage in, boolean room) throws Exception{
        int w = in.getWidth(), h = in.getHeight();
        int[] tex = in.getRGB(0, 0, w, h, null, 0, w);
        
        int id = glGenTextures();
        glBindTexture(GL_TEXTURE_2D, id);

        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_NEAREST);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_NEAREST);

        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_CLAMP_TO_EDGE);
		glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_CLAMP_TO_EDGE);


        glTexImage2D(GL_TEXTURE_2D, 0, GL_RGBA8, w, h, 0, GL_BGRA, GL_UNSIGNED_INT_8_8_8_8_REV, tex);

        if (room) this.room_tex.add(id);
        
        return id;
    }

    public void clear_room_tex() {
        for (int i: this.room_tex) {
            glDeleteTextures(i);
        }
        this.room_tex.clear();
    }

    public void delete_texture(int tex_id) {
        glDeleteTextures(tex_id);
    }


    //tex_id, real_world coords, tex coords
    //(u0, v0)     x
    //x     (u1, v1)
    public void draw_sprite(int tex_id, Vector2 in, double width, double height, double u0, double v0, double u1, double v1) {
        Vector2 offs = new Vector2(width / 2, height / 2);
        float[] verttl = converted_pos(Vector2.add(in, offs._invert_x()));
        float[] verttr = converted_pos(Vector2.add(in, offs));
        float[] vertbl = converted_pos(Vector2.add(in, offs._invert_x()._invert_y()));
        float[] vertbr = converted_pos(Vector2.add(in, offs._invert_y()));

        float[] verts = {
            verttl[0], verttl[1], (float)u0, (float)v0, //top lef
            verttr[0], verttr[1], (float)u1, (float)v0, //top right
            vertbl[0], vertbl[1], (float)u0, (float)v1, //bottom left
            vertbr[0], vertbr[1], (float)u1, (float)v1  //bottom right
        };

        int first_vert = this.vbo_ind / 16;

        int[] inds = {
            0 + first_vert, 1 + first_vert, 2 + first_vert,
            1 + first_vert, 3 + first_vert, 2 + first_vert //two triangles for quad
        };

        this.submit(tex_id, this.ebo_ind, inds.length);
        this.bind_draw(verts, inds);

    }

    //triangulated polygon already. I think POlygon.java has a triangulation method.
    //verts provided in global coordinates
    //verts and uvs match up.
    public void draw_polygon(int tex_id, Vector2[] verts, Vector2[] uvs, int[] triangles) {
        float[] out_verts = new float[verts.length * 4];

        for (int x = 0; x<verts.length; x++) {
            float[] temp = converted_pos(verts[x]);
            out_verts[4 * x] = temp[0];
            out_verts[4 * x + 1] = temp[1];
            out_verts[4 * x + 2] = (float)uvs[x].x;
            out_verts[4 * x + 3] = (float)uvs[x].y;
        }
        int first_vert = this.vbo_ind / 16;

        int[] out_inds = new int[triangles.length];
        for (int x = 0; x<triangles.length; x++) out_inds[x] = triangles[x] + first_vert;

        this.submit(tex_id, this.ebo_ind, out_inds.length);
        this.bind_draw(out_verts, out_inds);

    }

    public void bind_draw(float[] verts, int[] inds) {
        glBindBuffer(GL_ARRAY_BUFFER, this.vbo);
        glBufferSubData(GL_ARRAY_BUFFER, this.vbo_ind, verts);
        this.vbo_ind += verts.length * 4;

        // glBindVertexArray(this.vao); //technically optional since we never rebind a new VAO
        glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, this.ebo);
        glBufferSubData(GL_ELEMENT_ARRAY_BUFFER, this.ebo_ind, inds);
        this.ebo_ind += inds.length * 4;
    }

    public void submit(int tex_id, int first_vert, int ind_count) {
        if (!this.calls.isEmpty()) {
            DrawCall last = this.calls.get(this.calls.size() - 1);
            if (last.tex_id == tex_id) {
                last.index_count += ind_count;
                return;
            }
        } 

        this.calls.add(new DrawCall(tex_id, first_vert, ind_count));
    }

    public void set_camera(double x, double y) {
        this.camx = (float)x;
        this.camy = (float)y;
    }

    public void render() {
        glClearColor(0.2f, 0.3f, 0.5f, 1);
        glClear(GL_COLOR_BUFFER_BIT);
        glUseProgram(this.shader);

        for (DrawCall i: this.calls) {
            glBindTexture(GL_TEXTURE_2D, i.tex_id);
            glDrawElements(GL_TRIANGLES, i.index_count, GL_UNSIGNED_INT, i.start_ind);
        }

        this.calls.clear();
        this.vbo_ind = this.ebo_ind = 0;
    }

    public float[] converted_pos(Vector2 in) {
        //put x and y between -1 to 1
        return new float[] {(float)(2 * (in.x - camx) / Camera.res_width), (float)(2 * (in.y - camy) / Camera.res_height)};
    }

    static String read_file(String path) throws IOException {
        try (BufferedReader in = DataManager.open(path)) {
            return in.lines().collect(Collectors.joining("\n"));
        }
    }

    static int make_shader(String vert, String frag) {
        int program = glCreateProgram();
        int[] types = {GL_VERTEX_SHADER, GL_FRAGMENT_SHADER};
        String[] sources = {vert, frag};
        for (int x = 0; x < 2; x++) {
            int s = glCreateShader(types[x]);
            glShaderSource(s, sources[x]);
            glCompileShader(s);
            if (glGetShaderi(s, GL_COMPILE_STATUS) == 0) throw new RuntimeException(glGetShaderInfoLog(s));
            glAttachShader(program, s);
        }
        glLinkProgram(program);
        if (glGetProgrami(program, GL_LINK_STATUS) == 0) throw new RuntimeException(glGetProgramInfoLog(program));
        return program;
    }
}

class DrawCall {
    int tex_id;
    int start_ind;
    int index_count;

    public DrawCall(int tex, int start, int count) {
        this.tex_id = tex;
        this.start_ind = start;
        this.index_count = count;
    }
}
