package com.dits.novaassure.utilities;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import javax.imageio.ImageIO;

/** Deterministic local upload fixture; contains no customer branding or private data. */
public final class RepublicFixtures {
    private RepublicFixtures() {}
    public static Path logo(String runId) throws Exception {
        Path file=Path.of("reports","republic","fixtures",runId+"-logo.png");
        Files.createDirectories(file.getParent());
        BufferedImage image=new BufferedImage(128,128,BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics=image.createGraphics();
        try {
            graphics.setColor(new Color(40,110,220)); graphics.fillRect(0,0,128,128);
            graphics.setColor(Color.WHITE); graphics.setFont(new Font("SansSerif",Font.BOLD,28));
            graphics.drawString("E2E",34,75);
        } finally { graphics.dispose(); }
        if(!ImageIO.write(image,"png",file.toFile())) throw new IllegalStateException("Unable to create PNG fixture");
        return file.toAbsolutePath();
    }
}
