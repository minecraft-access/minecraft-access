package org.mcaccess.minecraftaccess.features.point_of_interest;

import net.blay09.mods.balm.client.BalmClientRegistrars;

public class POIManager {
    public LockingHandler lockingHandler;
    ObjectTracker objectTracker;
    POIBlocks poiBlocks;
    POIEntities poiEntities;
    POIMarking poiMarking;

    public POIManager() {
        lockingHandler = new LockingHandler();
        objectTracker = new ObjectTracker();
        poiBlocks = new POIBlocks();
        poiEntities = new POIEntities();
        poiMarking = new POIMarking();
    }

    public void registerModules(BalmClientRegistrars registrars) {
        registrars.registerModule(lockingHandler);
        registrars.registerModule(objectTracker);
        registrars.registerModule(poiBlocks);
        registrars.registerModule(poiEntities);
        registrars.registerModule(poiMarking);
    }
}
