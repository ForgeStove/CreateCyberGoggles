package io.github.forgestove.create_cyber_goggles.foundation.config;
import io.github.forgestove.create_cyber_goggles.foundation.util.ClientUtil;
import io.github.forgestove.create_cyber_goggles.foundation.util.CommonUtil;
import io.github.forgestove.flexconfig.api.registration.ConfigChangeHandler;
public class SoundReloadHandler implements ConfigChangeHandler {
	@Override
	public void onChange(Object oldValue, Object newValue) {
		if (CommonUtil.isServer()) return;
		ClientUtil.mc.getSoundManager().reload();
	}
}
