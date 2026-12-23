/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.capability;

import com.google.common.collect.ImmutableList;
import java.util.ArrayList;
import java.util.List;
import nonamecrackers2.witherstormmod.client.audio.ISoundManager;

public class SoundManagersHolder {
    private final List<ISoundManager> managers = new ArrayList();

    public List<ISoundManager> getManagers() {
        return (List<ISoundManager>)(List)ImmutableList.copyOf(this.managers);
    }

    public void putManager(ISoundManager manager) {
        this.managers.add(manager);
    }
}
