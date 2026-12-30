package Main;

import static org.lwjgl.glfw.GLFW.GLFW_CONTEXT_VERSION_MAJOR;
import static org.lwjgl.glfw.GLFW.GLFW_CONTEXT_VERSION_MINOR;
import static org.lwjgl.glfw.GLFW.GLFW_OPENGL_CORE_PROFILE;
import static org.lwjgl.glfw.GLFW.GLFW_OPENGL_FORWARD_COMPAT;
import static org.lwjgl.glfw.GLFW.GLFW_OPENGL_PROFILE;
import static org.lwjgl.glfw.GLFW.GLFW_TRUE;
import static org.lwjgl.glfw.GLFW.glfwCreateWindow;
import static org.lwjgl.glfw.GLFW.glfwGetFramebufferSize;
import static org.lwjgl.glfw.GLFW.glfwGetPrimaryMonitor;
import static org.lwjgl.glfw.GLFW.glfwGetVideoMode;
import static org.lwjgl.glfw.GLFW.glfwInit;
import static org.lwjgl.glfw.GLFW.glfwMakeContextCurrent;
import static org.lwjgl.glfw.GLFW.glfwSetFramebufferSizeCallback;
import static org.lwjgl.glfw.GLFW.glfwSwapInterval;
import static org.lwjgl.glfw.GLFW.glfwWindowHint;
import static org.lwjgl.opengl.GL11.glViewport;

import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.image.AffineTransformOp;
import java.awt.image.BufferedImage;

import javax.swing.JFrame;
import javax.swing.JPanel;

import org.lwjgl.glfw.GLFWErrorCallback;
import org.lwjgl.glfw.GLFWVidMode;
import org.lwjgl.opengl.GL;

import Rendering.Camera;
import Rendering.GPU;
import Rendering.Text;
import UI.OptionPane;
import UI.Settings;

public class Start {
	// public static int screen_width = (int)Toolkit.getDefaultToolkit().getScreenSize().getWidth();
	// public static int screen_height = (int)Toolkit.getDefaultToolkit().getScreenSize().getHeight();
	static long window;
	
	public static JFrame frame = null;
	public static JPanel pane = null;
	public static GLFWVidMode mode;
	public static Graphics2D g = null;
	
	public static BufferedImage[] imgs = new BufferedImage[2];
	public static Graphics2D[] gs = new Graphics2D[2];
	static AffineTransform transform = AffineTransform.getScaleInstance(Camera.pixel_size, Camera.pixel_size);
	public static AffineTransformOp op = new AffineTransformOp(transform, AffineTransformOp.TYPE_NEAREST_NEIGHBOR);
	
	public static Camera cam = new Camera(0, 0);
	
	public static int count = 0, choice = 0;
	public static String location = "MENU";
	
	public static OptionPane o_pane;
	public static boolean typing = false;
	public static boolean pause = false;
	
	public static boolean in_game = false;
	
	public static void main(String[] args) {
		try {
			Text.start_font(Text.font_name);
			
			init();
			Settings.load_settings();
			// UI.main_menu();
			Game.game();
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
		
		imgs[0] = new BufferedImage(Camera.res_width, Camera.res_height + 2, BufferedImage.TYPE_INT_ARGB);
		imgs[1] = new BufferedImage(Camera.res_width, Camera.res_height + 2, BufferedImage.TYPE_INT_ARGB);
		
		gs[0] = (Graphics2D) imgs[0].getGraphics();
		gs[1] = (Graphics2D) imgs[1].getGraphics();

		cam.gpu = new GPU();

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
		glfwSetFramebufferSizeCallback(window, (win, fw, fh) -> glViewport(0, 0, fw, fh));
        glfwSwapInterval(1);          // vsync

        // 5. real pixel size (double on retina)
        int[] w = new int[1], h = new int[1];
        glfwGetFramebufferSize(window, w, h);
        glViewport(0, 0, w[0], h[0]);


        return window;
    }
}
