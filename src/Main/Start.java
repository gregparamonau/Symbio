package Main;

import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.opengl.GL11.*;

import java.awt.Graphics2D;

import org.lwjgl.glfw.GLFWErrorCallback;
import org.lwjgl.glfw.GLFWVidMode;
import org.lwjgl.opengl.GL;

import Rendering.Camera;
import Rendering.GPU;
import Rendering.Text;
import UI.OptionPane;
import UI.Settings;
import UI.UI;

public class Start {
	// public static int screen_width = (int)Toolkit.getDefaultToolkit().getScreenSize().getWidth();
	// public static int screen_height = (int)Toolkit.getDefaultToolkit().getScreenSize().getHeight();
	public static long window;
	
	public static GLFWVidMode mode;
	public static Graphics2D g = null;

	public static Camera cam = new Camera(0, 0);
	
	public static int count = 0, choice = 0;
	public static String location = "MENU";
	
	public static OptionPane o_pane;
	public static boolean typing = false;
	public static boolean pause = false;
	
	public static boolean in_game = false;
	
	public static void main(String[] args) {
		try {
			init();
			Settings.load_settings();
			UI.main_menu();
			// Game.game();
		} catch (Exception e) {
			e.printStackTrace();
			System.exit(0);
		}
	}
	
	public static void init() {
		// init_vis_start();
		window = glfw_init();

		Camera.res_width = (int)(mode.width() / Camera.pixel_size);
		Camera.res_height = (int)(mode.height() / Camera.pixel_size);

		cam.gpu = new GPU();
		Text.start_font(Text.font_name);
		cam.start_sprite();

		glfwSetMouseButtonCallback(window, (w, button, action, mods) -> UI.mouse_clicked(button, action));
		glfwSetInputMode(window, GLFW_CURSOR, GLFW_CURSOR_HIDDEN);

	}
	// public static void init_vis_start() {
	// 	Start.frame = new JFrame();
	//      Start.frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
	//      Start.frame.setUndecorated(true); // no window borders

	//      Start.pane = new JPanel() {
	//          @Override
	//          protected void paintComponent(Graphics g) {
	//         	 super.paintComponent(g);
	//         	 //Start.g.drawImage(Start.op.filter(Start.imgs[(count+1)%2], null), 0, 0, Start.pane);
	        	 
	//         	 g.drawImage(Start.op.filter(Start.imgs[(Start.count + 1)%2], null), 0, 0, this);
	//          }
	//      };
	//      Start.pane.setSize(Start.frame.getWidth(), Start.frame.getHeight());
	     
	//      Start.pane.setOpaque(true);
	//      Start.pane.setBackground(Color.WHITE);
	     
	//      GraphicsDevice gd = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();
	//      gd.setFullScreenWindow(Start.frame); // go fullscreen

	//      Start.frame.getContentPane().add(Start.pane); //now it's in the correct content pane
	//      Start.frame.setVisible(true); // show it

	//      Start.pane.revalidate(); // force layout
	//      Start.pane.repaint();    // initial draw
	// }

	public static long glfw_init() {
        //start
        GLFWErrorCallback.createPrint(System.err).set();
        if (!glfwInit()) throw new RuntimeException("GLFW didn't start");

		long monitor = glfwGetPrimaryMonitor();
		mode = glfwGetVideoMode(monitor);

        //set version of opengl
        glfwWindowHint(GLFW_CONTEXT_VERSION_MAJOR, 3);
        glfwWindowHint(GLFW_CONTEXT_VERSION_MINOR, 3);
        glfwWindowHint(GLFW_OPENGL_PROFILE, GLFW_OPENGL_CORE_PROFILE);
        glfwWindowHint(GLFW_OPENGL_FORWARD_COMPAT, GLFW_TRUE);

        //make window
        window = glfwCreateWindow(mode.width(), mode.height(), "Symbio", monitor, 0);
        if (window == 0) throw new RuntimeException("no window");

		//create camera bounds 

        // 4. connect OpenGL to it
        glfwMakeContextCurrent(window);
        GL.createCapabilities();      // no gl calls before this line
		glfwSetFramebufferSizeCallback(window, (win, fw, fh) -> { GPU.win_w = fw; GPU.win_h = fh; });
        glfwSwapInterval(1);          // vsync

        // 5. real pixel size (double on retina)
        int[] w = new int[1], h = new int[1];
        glfwGetFramebufferSize(window, w, h);
        glViewport(0, 0, w[0], h[0]);

		GPU.win_w = w[0];
		GPU.win_h = h[0];


        return window;
    }

	public static void paint_frame() {
		try {
			Start.cam.gpu.render();

			glfwSwapBuffers(Start.window);
			glfwPollEvents();

		}catch(Exception e) {e.printStackTrace();}
	}
}
