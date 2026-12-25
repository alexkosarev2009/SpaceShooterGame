package ru.k1riesshka.spaceshooter.objects;

import static ru.k1riesshka.spaceshooter.constants.GameSettings.SCALE;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.CircleShape;
import com.badlogic.gdx.physics.box2d.FixtureDef;
import com.badlogic.gdx.physics.box2d.World;

import ru.k1riesshka.spaceshooter.constants.GameSettings;

public class GameObject {
    protected int x;
    protected int y;
    protected short cBits;
    protected int width;
    protected int height;
    protected World world;
    protected Texture texture;
    protected Body body;

    GameObject(Texture texture, int x, int y, int width, int height, short cBits, World world) {
        this.width = width;
        this.height = height;
        this.x = x;
        this.y = y;
        this.world = world;
        this.cBits = cBits;
        this.texture = texture;

        body = createBody(x, y, world);
    }

    private Body createBody(float x, float y, World world) {
        BodyDef def = new BodyDef(); // def - defenition (определение) это объект, который содержит все данные, необходимые для посторения тела

        def.type = BodyDef.BodyType.DynamicBody; // тип тела, который имеет массу и может быть подвинут под действием сил
        def.fixedRotation = true; // запрещаем телу вращаться вокруг своей оси
        Body body = world.createBody(def); // создаём в мире world объект по описанному нами определению

        CircleShape circleShape = new CircleShape(); // задаём коллайдер в форме круга
        circleShape.setRadius(Math.max(width, height) * SCALE / 2.5f); // определяем радиус круга коллайдера

        FixtureDef fixtureDef = new FixtureDef();
        fixtureDef.filter.categoryBits = cBits;
        fixtureDef.shape = circleShape; // устанавливаем коллайдер
        fixtureDef.density = 0.1f; // устанавливаем плотность тела
        fixtureDef.friction = 1f; // устанвливаем коэффициент трения

        if (cBits == GameSettings.BULLET_BIT || cBits == GameSettings.SHIP_BIT) {
            fixtureDef.isSensor = true;
        }

        body.createFixture(fixtureDef).setUserData(this); // создаём fixture по описанному нами определению
        circleShape.dispose(); // так как коллайдер уже скопирован в fixutre, то circleShape может быть отчищена, чтобы не забивать оперативную память.

        body.setTransform(x * SCALE, y * SCALE, 0); // устанавливаем позицию тела по координатным осям и угол поворота
        return body;
    }

    public void draw(SpriteBatch batch) {
        batch.draw(texture, getX() - width / 2f, getY() - height / 2f, width, height);
    }

    public int getX() {
        return (int) (body.getPosition().x / SCALE);
    }

    public void setX(int x) {
        body.setTransform(x * SCALE, body.getPosition().y, 0);
    }

    public int getY() {
        return (int) (body.getPosition().y / SCALE);
    }

    public void setY(int y) {
        body.setTransform(body.getPosition().x, y * SCALE, 0);
    }

    public int getWidth() {
        return width;
    }

    public void setWidth(int width) {
        this.width = width;
    }

    public int getHeight() {
        return height;
    }

    public void setHeight(int height) {
        this.height = height;
    }

    public Body getBody() {
        return body;
    }
    public void dispose() {
        texture.dispose();
    }

    public void hit() {}

}
