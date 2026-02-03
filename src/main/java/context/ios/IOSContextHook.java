package context.ios;

import io.cucumber.java.Before;
import utils.ConfigLoader;

public class IOSContextHook {

    @Before(order = 1)
    public void setPlatform() {
        ConfigLoader.getInstance().setPlatform("ios");
    }
}
