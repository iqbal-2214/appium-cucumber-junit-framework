package context.android;

import io.cucumber.java.Before;
import utils.ConfigLoader;

public class AndroidContextHook {

    @Before(order = 1)
    public void setPlatform() {
        ConfigLoader.getInstance().setPlatform("android");
    }
}
