/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.util;

import java.io.File;
import java.io.FileNotFoundException;
import java.nio.file.Path;
import java.util.Scanner;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.forgespi.locating.IModFile;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class WitherStormModelDecoder {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final int VERSION = 0;

    public static void load(String id, CubeListBuilder builder, CubeDeformation def, float texScale) {
        IModFile modFile = ModList.get().getModFileById("witherstormmod").getFile();
        String[] tmp0 = new String[1];
        tmp0[0] = "assets/witherstormmod/models/witherstorm/" + id + ".wsm";
        Path path = modFile.findResource(tmp0);
        File file = new File(path.toString());
        try {
            Scanner scanner = new Scanner(file);
            boolean checkedVersion = false;
            while (true) {
                String line;
                block175: {
                    block162: {
                        if (!scanner.hasNextLine()) break;
                        line = scanner.nextLine();
                        if (checkedVersion) break block175;
                        if (!line.startsWith("v")) break block162;
                        try {
                            block135: {
                                block121: {
                                    if (Integer.valueOf(line.split("v")[0]).intValue() != 0) break block121;
                                    checkedVersion = true;
                                    break block135;
                                }
                                LOGGER.error("Outdated model version, please update to {}", Integer.valueOf(0));
                            }
                        }
                        catch (Exception e) {
                            LOGGER.error("Failed to parse version for '{}'", id);
                            e.printStackTrace();
                        }
                    }
                    LOGGER.error("Invalid version string. Must be of format 'v{version}'");
                    continue;
                }
                String[] functions = line.split(";");
                String[] var11 = functions;
                int var12 = var11.length;
                int var13 = 0;
                while (true) {
                    while (var13 < var12) {
                        String function = var11[var13];
                        try {
                            if (function.startsWith("texOffs")) {
                                String param = function.replaceAll("texOffs(", "").replaceAll(")", "");
                                String[] values = param.split(",");
                                int texX = Integer.valueOf(values[0]).intValue();
                                int texY = Integer.valueOf(values[1]).intValue();
                                builder.m_171514_(texX, texY);
                            } else {
                                if (function.startsWith("addBox")) {
                                    String param = function.replaceAll("addBox(", "").replaceAll(")", "");
                                    String[] values = param.split(",");
                                    float f = Float.valueOf(values[0]).floatValue();
                                    float f1 = Float.valueOf(values[0]).floatValue();
                                    float f2 = Float.valueOf(values[0]).floatValue();
                                    float f3 = Float.valueOf(values[0]).floatValue();
                                    float f4 = Float.valueOf(values[0]).floatValue();
                                    float f5 = Float.valueOf(values[0]).floatValue();
                                    builder.m_171496_(f, f1, f2, f3, f4, f5, def, texScale, texScale);
                                } else {
                                    LOGGER.warn("Unknown function '{}'. Ignoring", function);
                                }
                            }
                        }
                        catch (Exception e) {
                            LOGGER.error("Failed to parse function");
                            e.printStackTrace();
                        }
                        var13++;
                    }
                    break;
                }
                continue;
            }
            scanner.close();
        }
        catch (FileNotFoundException e) {
            LOGGER.warn("Failed to find model with id '{}'", id);
            e.printStackTrace();
        }
    }
}
