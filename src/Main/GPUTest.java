package Main;

import static org.lwjgl.opengl.GL11.glViewport;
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
import static org.lwjgl.opengl.GL20.glEnableVertexAttribArray;
import static org.lwjgl.opengl.GL20.glVertexAttribPointer;
import static org.lwjgl.opengl.GL30.glBindVertexArray;
import static org.lwjgl.opengl.GL30.glGenVertexArrays;
import static org.lwjgl.opengl.GL33.*;

import org.lwjgl.glfw.GLFWErrorCallback;
import org.lwjgl.opengl.GL;

import Logic.Vector2;
import Logic.Collision.Rectangle;
import Rendering.Camera;
import Rendering.GPU;

public class GPUTest {
    static String texture1 = "/extra_textures/background.png";
    static String texture2 = "/extra_textures/random_back.png";
    public static void main(String[] args) {
        long window = glfw_init();
        GPU gpu = new GPU();

        // Start.cam.pos.set(new Vector2(0, 0));
        gpu.set_camera(0, 0);
        Camera.res_width = 500;
		Camera.res_height = 300;

        int tex1 = 0, tex2 = 0;

        try {
            tex1 = gpu.load_texture(texture1, false);
            tex2 = gpu.load_texture(texture2, false);
        }catch(Exception e) {e.printStackTrace();};

        Rectangle tex1b = new Rectangle(-200, 0, 50, 50);
        Rectangle tex2b = new Rectangle(200, 100, 50, 50);


        while (!glfwWindowShouldClose(window)) {
            glfwPollEvents();         // keyboard, mouse, close button
            gpu.draw_sprite(tex1, tex1b.pos, tex1b.width, tex1b.height, 0, 0, 1, 1);
            gpu.draw_sprite(tex2, tex2b.pos, tex2b.width, tex2b.height, 0, 0, 1, 1);

            gpu.render();
            glfwSwapBuffers(window);  // show the frame

            try {Thread.sleep(10);}catch(Exception e) {};

            tex1b.pos.y = Math.sin(5 * glfwGetTime()) * 50;
            tex1b.pos.x = 50 * glfwGetTime() + -200;
            tex2b.width = Math.cos(5 * glfwGetTime()) * 50;
        }
        glfwTerminate();
    }


    public static long glfw_init() {
        //start
        GLFWErrorCallback.createPrint(System.err).set();
        if (!glfwInit()) throw new RuntimeException("GLFW didn't start");

        //set version of opengl
        glfwWindowHint(GLFW_CONTEXT_VERSION_MAJOR, 3);
        glfwWindowHint(GLFW_CONTEXT_VERSION_MINOR, 3);
        glfwWindowHint(GLFW_OPENGL_PROFILE, GLFW_OPENGL_CORE_PROFILE);
        glfwWindowHint(GLFW_OPENGL_FORWARD_COMPAT, GLFW_TRUE);

        //make window
        long window = glfwCreateWindow(1000, 800, "Symbio", 0, 0);
        if (window == 0) throw new RuntimeException("no window");

        // 4. connect OpenGL to it
        glfwMakeContextCurrent(window);
        GL.createCapabilities();      // no gl calls before this line
        glfwSwapInterval(1);          // vsync

        // 5. real pixel size (double on retina)
        int[] w = new int[1], h = new int[1];
        glfwGetFramebufferSize(window, w, h);
        glViewport(0, 0, w[0], h[0]);


        return window;
    }
}
