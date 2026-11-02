package entities;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Optional;

import entities.bows.Bow;
import entities.bows.Bows;
import entities.potions.Potion;
import entities.potions.Potions;
import entities.projectiles.Projectile;
import entities.projectiles.Projectiles;
import entities.staves.Staff;
import entities.staves.Staves;
import entities.swords.Sword;
import entities.swords.Swords;
import gfx.Animation;
import gfx.Animations;
import gfx.AssetStorage;
import json.DataType;
import json.JSON;
import json.KeyValuePair;
import tiles.Tile;
import tools.PathChanger;
import world.Camera;
import world.Room;
import world.World;

public class EntityManager {
    private static ArrayList<AttackBox> attackBoxes;
    private static ArrayList<AttackBox> newAttackBoxes;
    public ArrayList<Entity> entities;
    private ArrayList<Entity> toRemove;
    private ArrayList<Entity> toAdd;
    public static float scale = 1;
    public static HashMap<Integer,EntityInfo> entityInfos;

    public static float attackDamageMultiplier = 1f;

    private ArrayList<Entity> toView;
    public boolean loading = false;
    public ArrayList<Room> roomsToUpdate = new ArrayList<Room>();
    public EntityManager() {
        entities = new ArrayList<Entity>();
        toRemove = new ArrayList<Entity>();
        toAdd = new ArrayList<Entity>();
        toView = new ArrayList<Entity>();
        attackBoxes = new ArrayList<AttackBox>();
        newAttackBoxes = new ArrayList<AttackBox>();
    }
    public void loadEntityData(){
        entityInfos = new HashMap<Integer,EntityInfo>();
        File[] files = new File(PathChanger.changePath("res\\json\\entities")).listFiles();
        if(files == null){
            System.out.println("No entity files found!");
            return;
        }
        for(File f : files){
            if(f.isDirectory()){
                continue;
            }
            if(!f.getName().endsWith(".json")){
                continue;
            }
            EntityInfo e = loadEntityFile(f);
            
            if(e==null){
                System.out.println("Error parsing " + f.getName());
                continue;
            }
            if(entityInfos.containsKey(e.id)){
                System.out.println("Entity with id " + e.id + " already exists! Skipping " + f.getName());
                continue;
            }
            entityInfos.put(e.id, e);
            System.out.println("Loaded entity: " + e.name + " with id: " + e.id);
        }
        
        

    }
    private EntityInfo loadEntityFile(File f){
        JSON json = new JSON(f);
        KeyValuePair c = json.parse("");
        EntityInfo e = new EntityInfo();

        Optional.ofNullable(tryLoadEntityInfoData(c, "id")).ifPresent(data -> e.setID(data.getInteger()));
        e.setName("UnKnown");
        Optional.ofNullable(tryLoadEntityInfoData(c, "name")).ifPresent(data -> e.setName(data.getString()));
        
        
        Optional.ofNullable(tryLoadEntityInfoData(c, "speed")).ifPresent(data -> e.setSpeed(data.getFloat()));
        Optional.ofNullable(tryLoadEntityInfoData(c, "health")).ifPresent(data -> e.setHealth(data.getInteger()));
        Optional.ofNullable(tryLoadEntityInfoData(c, "type")).ifPresent(data -> e.setType(data.getString()));
        
        Optional.ofNullable(tryLoadEntityInfoData(c, "ai")).ifPresent(data -> e.setAI(data.getString()));
        Optional.ofNullable(tryLoadEntityInfoData(c, "tunnel")).ifPresent(data -> e.setTunnel(data.getString()));
        
        
        // System.out.println("SCALE IS " + scale);
        Optional.ofNullable(tryLoadEntityInfoData(c, "width")).ifPresent(data -> e.setWidth((int)(data.getInteger()*scale)));
        Optional.ofNullable(tryLoadEntityInfoData(c, "height")).ifPresent(data -> e.setHeight((int)(data.getInteger()*scale)));
        Optional.ofNullable(tryLoadEntityInfoData(c, "light_source")).ifPresent(data -> e.setLightSource(data.getBoolean()));
        Optional.ofNullable(tryLoadEntityInfoData(c, "light_radius")).ifPresent(data -> e.setLightRadius(data.getInteger()));
        Optional.ofNullable(tryLoadEntityInfoData(c, "light_color")).ifPresent(data -> e.setLightColor(Color.decode(data.getString())));
        Optional.ofNullable(tryLoadEntityInfoData(c, "light_transparency")).ifPresent(data -> e.setLightTransparency(data.getFloat()));
        Optional.ofNullable(tryLoadEntityInfoData(c, "invisTime")).ifPresent(data -> e.setInvisTime(data.getInteger()));
        Optional.ofNullable(tryLoadEntityInfoData(c, "immune")).ifPresent(data -> {
            DataType[] imm = data.getArray();
            String[] immuneList = new String[imm.length];
            for(int i = 0; i < imm.length; i++){
                immuneList[i] = imm[i].getString();
            }
            e.setImmune(immuneList);
        });
        Optional.ofNullable(tryLoadEntityInfoData(c, "solid")).ifPresent(data -> e.setSolid(data.getBoolean()));
        Optional.ofNullable(tryLoadEntityInfoData(c, "movable")).ifPresent(data -> e.setMovable(data.getBoolean()));

        Optional.ofNullable(tryLoadEntityInfoData(c, "texture")).ifPresent(data -> {
            BufferedImage texture = AssetStorage.images.get(data.getString());
            e.setTexture(texture);
        });
        Optional.ofNullable(tryLoadEntityInfoData(c, "animations")).ifPresent(data -> {
            HashMap<String, Animation> hashMap = new HashMap<String,Animation>();
            KeyValuePair animations = c.findChild("animations");
            
            for(KeyValuePair ans: animations.getObject()){
                String a = ans.getKey();
                String b = ans.getString();
                if(b==null || b.equals("")){
                    continue;
                }else{
                    hashMap.put(a, Animations.animations.get(b));    
                }
            }
            if(hashMap.size()==0){
                System.out.println("No animations found for " + e.name);
            }else{
                e.setAnimations(hashMap);
            }
        });
        return e;
        
    }
    private KeyValuePair tryLoadEntityInfoData(KeyValuePair source, String key){
        try{
            return source.findChild(key);
        }catch(Exception e){
            System.out.println("Error loading " + key + " from " + source.getKey());
            return null;
        }
    }
    public Entity spawnEntity(int id,int subID, double x, double y){
        boolean solid = World.map.checkIfSolid((int)(x/Tile.tileSize), (int)(y/Tile.tileSize));
        Entity c = generateEntityWithID(id, subID, x, y);
        if(solid && c.info.type=="Creature"){
            return null;
        }
        if(id==0){
            World.player = c;
            Camera.setEntityToCenter(c);
        }
        for(Room r : World.map.rooms){
            if(r.structure==null){
                continue;
            }
            if(r.bounds.intersects(c.bounds)){
                c.setHomeRoom(r);
                r.addEntity(c);
                break;
            }
        }
        return c;
    }
    public Entity generateProjectile(Projectile info, int x, int y, int rotation){
        EntityInfo i = entityInfos.get(35);
        Entity c = new Entity(i,x,y);
        c.projectileInfo = info;
        c.rotation = rotation;
        c.ai.lateInit();
        for(Room r : World.map.rooms){
            if(r.bounds.intersects(c.bounds)){
                c.setHomeRoom(r);
                r.addEntity(c);
                break;
            }
        }
        return c;
    }
    public Entity generateSword(Sword info){
        EntityInfo i = entityInfos.get(27);
        Entity c = new Entity(i,0,0);
        c.swordInfo = info;
        c.loadBasicInfo();
        return c;
    }
    public Entity generateStaff(Staff info){
        EntityInfo i = entityInfos.get(36);
        Entity c = new Entity(i,0,0);
        c.staffInfo = info;
        c.loadBasicInfo();
        return c;
    }
    public Entity generateBow(Bow info){
        EntityInfo i = entityInfos.get(37);
        Entity c = new Entity(i,0,0);
        c.bowInfo = info;
        c.loadBasicInfo();
        return c;
    }
    public Entity generatePotion(Potion info){
        EntityInfo i = entityInfos.get(26);
        Entity c = new Entity(i,0,0);
        c.potionInfo = info;
        c.loadBasicInfo();
        return c;

    }
    public Entity generateEntityWithID(int id, int subID, double x, double y){
        Entity c = new Entity(entityInfos.get(id),x,y);
        if(id==0){
            System.out.println("Player loaded");
            World.player = c;
            Camera.setEntityToCenter(c);
        }
        switch (id) {
            case 26:
                c.potionInfo = Potions.potions.get(subID);
                break;
            case 27:
                c.swordInfo = Swords.swords.get(subID);
                break;
            case 35:
                c.projectileInfo = Projectiles.projectiles.get(subID);
                break;
            case 36:
                c.staffInfo = Staves.staves.get(subID);
                break;
            case 37:
                c.bowInfo = Bows.bows.get(subID);
                break;
            default:
                break;
        }
        c.loadBasicInfo();
        return c;
    }
    private Entity checkForPlayers(){
        for(Entity e: entities){
            if(e.info.id==0){
                return e;
            }
        }
        for(Entity e : toAdd){
            if(e.info.id==0){
                return e;
            }
        }
        return null;
    }
    public static int findIDWithName(String name){
        for (Map.Entry<Integer, EntityInfo> entry : entityInfos.entrySet()) {
            EntityInfo entityInfo = entry.getValue();
            if(entityInfo.name.equals(name)) {
                return entityInfo.id;
            }
        }
        return -1;
    }
    public void addEntity(Entity e){
        toAdd.add(e);
    }
    public void removeEntity(Entity e){
        if(e.homeRoom!=null){
            e.homeRoom.removeEntity(e);
        }else{
            toRemove.add(e);
        }
    }
    public void clearEntities(){
        roomsToUpdate.clear();
        for(Entity e : entities){
            toRemove.add(e);
        }
    }

    public static void addAttackBox(AttackBox a){
        newAttackBoxes.add(a);
    }
    public void render(Graphics g){
        
        if(World.player==null){
            return;
        }
        
        toView.clear();
        toView.addAll(entities);
        
        toView.sort(Comparator.comparingDouble(e -> e.bounds.getCenterY()));
        Iterator<Entity> iterator = toView.iterator();
        
        while(iterator.hasNext()){
            Entity e = iterator.next();
            
            if(e==null){
                return;
            }
            e.render(g);
        }
        
    }
    public void update(){
        
        if(!loading){
            entities = new ArrayList<Entity>();
            // entities.add(World.player);
            //put loaded rooms in list.
            if(World.map.rooms!=null){
                for(Room room : World.map.rooms){
                    if(roomsToUpdate.contains(room)){
                        continue;
                    }
                    // System.out.println(room.bounds.x + " " + room.bounds.y + " " + room.bounds.width + " " + room.bounds.height);
                    if(World.player.bounds.intersects(room.bounds)){
                        roomsToUpdate.add(room);
                        room.resetEntityClocks();
                        System.out.println("Add room to list");
                    }
                }
            }
            //For every room loaded, update entities.
            // System.out.println("RoomsTo Update: ");
            World.entityCollisionBoxes.clear();
            for(Room room : roomsToUpdate){
                room.updateCollisionBoxes();
            }
            for(Room room : roomsToUpdate){
                // System.out.println(room.structure.name);
                room.updateEntities();
                entities.addAll(room.entities);
            }
            entities.addAll(toAdd);
            entities.removeAll(toRemove);
            // if(World.player!=null){
            //     World.player.update();
            // }
        }
        attackBoxes.addAll(newAttackBoxes);
        newAttackBoxes.clear();
        if(!loading){

            for(AttackBox a : attackBoxes){
                for(Entity e : entities){


                    //If attack source is same as entity or type of enemy that has ignore enemy -> continue;
                    if(e.equals(a.source) || e.equals(a.ignoreEntity)){
                        continue;
                    }

                    //If two projectiles are the same type -> ignore 
                    
                    if(a.source.projectileInfo!=null&&e.projectileInfo!=null){
                        if(a.source.projectileInfo.id==e.projectileInfo.id){
                            continue;
                        }
                    }
                    if(e.info.type==null){
                        continue;
                    }
                    //If entity is something else than Creature -> ignore.
                    if(!e.info.type.equals("Creature")){
                        continue;
                    }
                    
                    if(a.bounds.intersects(e.bounds)){
                        boolean canharm = true;
                        System.out.println("Type of damage: " + a.type);
                        
                        for(String s : e.info.immune){
                            System.out.println("Immune to: " + s);
                            if(a.type.equals(s)){
                                canharm = false;
                                break;
                            }
                        }
                        
                        if(canharm){
                            int modifiedDamage = (int)(attackDamageMultiplier*a.damage);
                            System.out.println("Dealing ["+modifiedDamage+"] damage to " + e.name);
                            
                            e.harm(modifiedDamage);
                            e.giveMomentum(a.direction, 10);
                            if(a.source.info.type.equals("Projectile")){
                                removeEntity(a.source);
                            }
                        }
                    }
                }
            }
        }
        attackBoxes.clear();
        
    }
    public ArrayList<Entity> getEntities(){return entities;}
}
