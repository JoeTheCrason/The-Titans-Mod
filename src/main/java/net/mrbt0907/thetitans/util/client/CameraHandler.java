package net.mrbt0907.thetitans.util.client;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.mrbt0907.thetitans.util.math.Maths;

/**Shakes the camera of the client*/
public class CameraHandler
{
	private static float cameraShake;
	public static float cameraShakeRate = 0.01F;

	public static void shakeCamera(float magnitude)
	{
		shakeCamera(magnitude, false);
	}

	public static void shakeCamera(float magnitude, boolean setValue)
	{
		cameraShake = Math.max(setValue ? magnitude : Math.max(cameraShake, magnitude), 0.0F);
	}

	@SubscribeEvent
	public static void onCameraSetup(ViewportEvent.ComputeCameraAngles event)
	{
		if (cameraShake <= 0.0F || Minecraft.getInstance().isPaused()) return;
		Camera camera = event.getCamera();
		camera.move(Maths.random(-cameraShake, cameraShake), Maths.random(-cameraShake, cameraShake), Maths.random(-cameraShake, cameraShake));
		cameraShake = Maths.adjust(cameraShake, 0.0F, cameraShakeRate);
	}
}
