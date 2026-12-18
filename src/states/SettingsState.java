package states;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;

import gfx.Transition;
import ui.Container;
import ui.PauseMenu;
import utils.pennanen.GameInstance;


public class SettingsState extends State{
    private Container container;
    private boolean alreadyInitialized = false;
    @Override
    public void update() {
        if(running){
            int x = GameInstance.window.width /2 - container.bounds.width/2;
            int y = GameInstance.window.height /2- container.bounds.height/2;
            container.setPosition(x, y);
            
            container.centerElements();
            container.spaceOutVertically(35);
            Container.focus = false;
            container.update();
        }else{
            State.transition.update();
        }
    }

    @Override
    public void render(Graphics g) {
        container.render(g);
        g.setColor(Color.white);
        g.setFont(new Font("Serif",Font.BOLD,25));
        g.drawString("Settings", 25, 50);
        
        if(transition !=null){
            transition.render(g);
        }
    }

    @Override
    public void init() {
        System.out.println("Settings State init");
        container = PauseMenu.containers.get("settings");
        PauseMenu.setContainer(container);
        if(!alreadyInitialized){
            alreadyInitialized = true;
        }
        Transition.canContinue = true;
    }

    @Override
    public void updateOnceBetweenTransitions() {
        container.update();
    }
    
}
