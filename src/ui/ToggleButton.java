package ui;

import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

import gfx.AssetStorage;
import utils.pennanen.GameInstance;
public class ToggleButton extends FunctionalElement{
    private BufferedImage texture;
    public boolean toggled = false;
    private BufferedImage toggleTrue;
    private BufferedImage toggleFalse;
    public ToggleButton(int x, int y, Text t) {
        super(x, y);
        toggleTrue = AssetStorage.images.get("toggle_true");
        toggleFalse = AssetStorage.images.get("toggle_false");
        // texture = UIFactory.generateBorder(t.textImage, UIFactory.buttonData.borderThickness);
        texture = t.textImage;
        BufferedImage toggleImage = AssetStorage.images.get("toggle_true");
        bounds = new Rectangle(x, y,
            texture.getWidth() + 10 + toggleImage.getWidth(),
            Math.max(texture.getHeight(), toggleImage.getHeight() + 2));
    }
    public ToggleButton(int x, int y, BufferedImage tex){
        super(x, y);
        this.texture = tex;
        BufferedImage toggleImage = AssetStorage.images.get("toggle_true");
        bounds = new Rectangle(x, y,
            texture.getWidth() + 10 + toggleImage.getWidth(),
            Math.max(texture.getHeight(), toggleImage.getHeight() + 2));
    }
    @Override
    public void updateAdditional() {
        toggled = GameInstance.window.frame.isUndecorated();
    }
    
    @Override
    public void render(Graphics g) {
        // g.setColor(bg);
        // g.fillRect(bounds.x,bounds.y,bounds.width,bounds.height);

        
        g.drawImage(texture, bounds.x, bounds.y, null);
        
        g.setColor(brd);
        g.drawRect(bounds.x,bounds.y,bounds.width,bounds.height);
        if(toggled){
            g.drawImage(toggleTrue, bounds.x+bounds.width-toggleTrue.getWidth(), bounds.y+5, null);
        }else{
            g.drawImage(toggleFalse, bounds.x+bounds.width-toggleFalse.getWidth(), bounds.y+5, null);
        }
    }
    
}
