package ui;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.image.BufferedImage;

public class SliderSelector extends FunctionalElement{
    private int sliderValue = 50;
    private BufferedImage texture;
    public SliderSelector(int x, int y, Text t,float value) {
        super(x, y);
        texture = t.textImage;
        bounds = new java.awt.Rectangle(x,y,200,20);
        sliderValue = (int)(value * bounds.width);
    }

    @Override
    public void updateAdditional() {
        
    }
    public void updateValue(int mouseX){
        sliderValue = mouseX - bounds.x;
        if(sliderValue < 0){
            sliderValue = 0;
        }
        if(sliderValue > bounds.width){
            sliderValue = bounds.width;
        }
    }
    public float getValue(){
        float value = (float)sliderValue / (float)bounds.width;
        if(value > 1){
            value = 1;
        }
        return value;
    }
    @Override
    public void render(Graphics g) {
        g.setColor(brd);
        g.drawRect(bounds.x, bounds.y, bounds.width, bounds.height);
        g.setColor(Color.GREEN);
        g.fillRect(bounds.x + 5, bounds.y + 5, Math.min(sliderValue, bounds.width - 10), bounds.height - 10);
        g.drawImage(texture, bounds.x-texture.getWidth()-10, bounds.y-texture.getHeight()/2+bounds.height/2, null);
    }
    
}
