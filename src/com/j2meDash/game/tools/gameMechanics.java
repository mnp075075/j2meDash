package com.j2meDash.game.tools;

import com.j2meDash.main.MainApp;
import com.j2meDash.menu.GameOverScreen;
import com.j2meDash.pars.LevelParser;
import com.oracle.util.logging.Level;

import javax.microedition.lcdui.Image;

import com.j2meDash.game.NewGameEngine;
import com.j2meDash.game.mode.*;

public class gameMechanics {
    private MainApp mainApp;
    private NewGameEngine ge;
    private LevelParser lbp = new LevelParser();
    private GameOverScreen gameOver = new GameOverScreen(mainApp);

    public static final int VERTICAL = 0x01;
    public static final int HORIZONTAL = 0x02;

    public gameMechanics(MainApp mainApp) {
        this.mainApp = mainApp;
    }

    public void changeGamemode(byte gamemode) {
        switch (gamemode) {
            case 0x01:
                if (NewGameEngine.cubeGM == null) NewGameEngine.cubeGM = new cube(mainApp);
                NewGameEngine.inputHandler = NewGameEngine.cubeGM;
                System.out.println("[INFO/changeGamemode()] Changed gamemode to [CUBE] with byte number: " + gamemode);
                break;
            case 0x02:
                if (NewGameEngine.shipGM == null) NewGameEngine.shipGM = new ship(mainApp);
                NewGameEngine.inputHandler = NewGameEngine.shipGM;
                System.out.println("[INFO/changeGamemode()] Changed gamemode to [SHIP] with byte number: " + gamemode);
                break;
            case 0x03:
                if (NewGameEngine.ballGM == null) NewGameEngine.ballGM = new ball(mainApp);
                NewGameEngine.inputHandler = NewGameEngine.ballGM;
                System.out.println("[INFO/changeGamemode()] Changed gamemode to [BALL] with byte number: " + gamemode);
                break;
            case 0x04:
                if (NewGameEngine.ufoGM == null) NewGameEngine.ufoGM = new ufo(mainApp);
                NewGameEngine.inputHandler = NewGameEngine.ufoGM;
                System.out.println("[INFO/changeGamemode()] Changed gamemode to [UFO] with byte number: " + gamemode);
                break;
            case 0x05:
                if (NewGameEngine.waveGM == null) NewGameEngine.waveGM = new wave(mainApp);
                NewGameEngine.inputHandler = NewGameEngine.waveGM;
                System.out.println("[INFO/changeGamemode()] Changed gamemode to [WAVE] with byte number: " + gamemode);
                break;
            case 0x06:
                if (NewGameEngine.robotGM == null) NewGameEngine.robotGM = new robot(mainApp);
                NewGameEngine.inputHandler = NewGameEngine.robotGM;
                System.out.println("[INFO/changeGamemode()] Changed gamemode to [ROBOT] with byte number: " + gamemode);
                break;
            case 0x07:
                if (NewGameEngine.spiderGM == null) NewGameEngine.spiderGM = new spider(mainApp);
                NewGameEngine.inputHandler = NewGameEngine.spiderGM;
                System.out.println("[INFO/changeGamemode()] Changed gamemode to [SPIDER] with byte number: " + gamemode);
                break;
            case 0x08:
                if (NewGameEngine.swingGM == null) NewGameEngine.swingGM = new swing(mainApp);
                NewGameEngine.inputHandler = NewGameEngine.swingGM;
                System.out.println("[INFO/changeGamemode()] Changed gamemode to [SWING] with byte number: " + gamemode);
                break;
            default: 
                System.out.println("[ERROR/changeGamemode()] Unhandled Exception: gamemode=" + gamemode + " invalid");
                break;
        }
    }

    public void startPosition(int x, int y) {
        if (x < 0) System.out.println("[ERROR/startPosition()] Argument x=" + x + " is smaller than 0");
        else {
            NewGameEngine.playerX = x;
            NewGameEngine.playerY = y;
            System.out.println("[INFO/startPosition()] Start position placed at x=" + x + " y=" + y);
        }
    }

    public Image rotateSprite(Image srcImg, double degrees) {
        int srcWidth = srcImg.getWidth();
        int srcHeight = srcImg.getHeight();

        int[] srcPixels = new int[srcWidth * srcHeight];
        srcImg.getRGB(srcPixels, 0, srcWidth, 0, 0, srcWidth, srcHeight);

        double radians = Math.toRadians(degrees);
        double cos = Math.cos(radians);
        double sin = Math.sin(radians);

        if (degrees == 0 || degrees == 360) {
            cos = 1.0;
            sin = 0.0;
        } else if (degrees == 90) {
            cos = 0.0;
            sin = 1.0;
        } else if (degrees == 180) {
            cos = -1.0;
            sin = 0.0;
        } else if (degrees == 270) {
            cos = 0.0;
            sin = -1.0;
        }

        int destWidth = (int) Math.ceil(Math.abs(srcWidth * cos) + Math.abs(srcHeight * sin));
        int destHeight = (int) Math.ceil(Math.abs(srcWidth * sin) + Math.abs(srcHeight * cos));

        int[] destPixels = new int[destWidth * destHeight];

        double srcCenterX = (srcWidth - 1) / 2.0;
        double srcCenterY = (srcHeight - 1) / 2.0;
        double destCenterX = (destWidth - 1) / 2.0;
        double destCenterY = (destHeight - 1) / 2.0;

        for (int yDest = 0; yDest < destHeight; yDest++) {
            double dy = yDest - destCenterY;
            int destRowOffset = yDest * destWidth;

            for (int xDest = 0; xDest < destWidth; xDest++) {
                double dx = xDest - destCenterX;

                int xSrc = (int) Math.round(dx * cos + dy * sin + srcCenterX);
                int ySrc = (int) Math.round(-dx * sin + dy * cos + srcCenterY);

                int destIndex = destRowOffset + xDest;

                if (xSrc >= 0 && xSrc < srcWidth && ySrc >= 0 && ySrc < srcHeight) {
                    int srcIndex = (ySrc * srcWidth) + xSrc;
                    destPixels[destIndex] = srcPixels[srcIndex];
                } else {
                    destPixels[destIndex] = 0x00000000; 
                }
            }
        }
        // System.out.println("[DEBUG]/[gameMechanics.rotateSprite()] destWidth=" + destWidth + " destHeight=" + destHeight);
        return Image.createRGBImage(destPixels, destWidth, destHeight, true);
    }

    public Image mirrorSprite(Image srcImg, int orientation) {
        int width = srcImg.getWidth();
        int height = srcImg.getHeight();
        int[] argb = new int[width * height];
        srcImg.getRGB(argb, 0, width, 0, 0, width, height);
        if (orientation == HORIZONTAL) {
            for (int y_axis = 0; y_axis < height; y_axis++) {
                for (int x_axis = 0; x_axis < width/2; x_axis++) {
                    int temp = argb[y_axis * width + x_axis];
                    argb[y_axis * width + x_axis] = argb[(y_axis + 1) * width - x_axis - 1];
                    argb[(y_axis + 1) * width - x_axis - 1] = temp;
                }
            }
            return Image.createRGBImage(argb, width, height, true);
        } else if (orientation == VERTICAL) {
            for (int y_axis = 0; y_axis < height/2; y_axis++) {
                for (int x_axis = 0; x_axis < width; x_axis++) {
                    int temp = argb[y_axis * width + x_axis];
                    argb[y_axis * width + x_axis] = argb[(width - y_axis - 1)*width + x_axis];
                    argb[(width - y_axis - 1)*width + x_axis] = temp;
                }
            }
            return Image.createRGBImage(argb, width, height, true);
        } else {
            System.out.println("[ERROR/mirrorSprite()] Unhandled Exception: orientation=" + orientation + " invalid");
            return null;
        }
    }

    public void checkCollision(int objectX, int objectY, int objectW, int objectH, int objectID) {
        int pHazardLeft = NewGameEngine.playerX-NewGameEngine.playerWHazard;
        int pHazardRight = NewGameEngine.playerX;
        int pHazardTop = NewGameEngine.playerY-NewGameEngine.playerHHazard;
        int pHazardBottom = NewGameEngine.playerY;

        int pBodyLeft = NewGameEngine.playerX-(NewGameEngine.playerWHazard+NewGameEngine.playerWBody)/2;
        int pBodyRight = NewGameEngine.playerX-(NewGameEngine.playerWHazard-NewGameEngine.playerWBody)/2;
        int pBodyTop = NewGameEngine.playerY-(NewGameEngine.playerHHazard+NewGameEngine.playerHBody)/2;
        int pBodyBottom = NewGameEngine.playerY-(NewGameEngine.playerHHazard-NewGameEngine.playerHBody)/2;

        int objectLeft = objectX-objectW;
        int objectRight = objectX;
        int objectTop = objectY-objectH;
        int objectBottom = objectY;

        boolean valueBody = pBodyLeft <= objectRight && pBodyRight >= objectLeft && pBodyTop <= objectBottom && pBodyBottom >= objectTop;
        boolean valueHazard = pHazardLeft <= objectRight && pHazardRight >= objectLeft && pHazardTop <= objectBottom && pHazardBottom >= objectTop;

        if (objectID == 0x02) { // TODO: replace this with the group of hazardous objects
            if (valueHazard) {
                System.out.println("[INFO/player] Player has died (Hazard hitbox)");
                mainApp.show(gameOver);
            }
        } else if (objectID == 0x01) { // TODO: replace this with the group of non-hazardous objects
            if (valueBody) {
                System.out.println("[INFO/player] Player has died (Body hitbox)");
                if (gameOver == null) gameOver = new GameOverScreen(mainApp);
                mainApp.show(gameOver);
            } else if (pBodyTop > objectBottom) {
                if (objectBottom > pHazardTop) {
                    switch (NewGameEngine.playerGamemode) {
                        case 0x01: // cube
                            NewGameEngine.playerY += objectBottom - pHazardTop;
                            NewGameEngine.playerPrintingY += objectBottom - pHazardTop;
                            break;
                        case 0x02: // ship
                            NewGameEngine.playerY += (NewGameEngine.playerInbound) ? (objectBottom - pHazardTop) : 0;
                            NewGameEngine.playerPrintingY += (NewGameEngine.playerInbound) ? (objectBottom - pHazardTop) : 0;
                            break;
                        case 0x03: // ball
                            break;
                        case 0x04: // ufo
                            break;
                        case 0x05: // wave
                            break;
                        case 0x06: // robot
                            break;
                        case 0x07: // spider
                            break;
                        case 0x08: // swing
                            break;
                        default:
                            System.err.println("[ERROR/checkCollision()] Unhandled Exception: NewGameEngine.playerGamemode out of bounds");
                    }
                    NewGameEngine.playerCeiled = NewGameEngine.playerInbound;
                } else {
                    if (!NewGameEngine.playerInbound) NewGameEngine.playerInbound = true;
                    if (pHazardLeft > objectRight) NewGameEngine.playerInbound = false;
                    NewGameEngine.playerGrounded = NewGameEngine.playerInbound && objectBottom == pHazardTop && pHazardLeft <= objectRight && pHazardRight >= objectLeft;
                }
            } else if (pBodyBottom < objectTop) {
                if (objectTop < pHazardBottom) {
                    switch (NewGameEngine.playerGamemode) {
                        case 0x01: // cube
                            NewGameEngine.playerY -= pHazardBottom - objectTop;
                            NewGameEngine.playerPrintingY -= pHazardBottom - objectTop;
                            break;
                        case 0x02: // ship
                            NewGameEngine.playerY -= (NewGameEngine.playerInbound) ? (pHazardBottom - objectTop) : 0;
                        NewGameEngine.playerPrintingY -= (NewGameEngine.playerInbound) ? (pHazardBottom - objectTop) : 0;
                            break;
                        case 0x03: // ball
                            break;
                        case 0x04: // ufo
                            break;
                        case 0x05: // wave
                            break;
                        case 0x06: // robot
                            break;
                        case 0x07: // spider
                            break;
                        case 0x08: // swing
                            break;
                        default:
                            System.err.println("[ERROR/checkCollision()] Unhandled Exception: NewGameEngine.playerGamemode out of bounds");
                    }
                    NewGameEngine.playerGrounded = NewGameEngine.playerInbound;
                } else {
                    if (!NewGameEngine.playerInbound) NewGameEngine.playerInbound = true;
                    if (pHazardLeft > objectRight) NewGameEngine.playerInbound = false;
                    NewGameEngine.playerGrounded = NewGameEngine.playerInbound && objectTop == pHazardBottom && pHazardLeft <= objectRight && pHazardRight >= objectLeft;
                }
            }
        }
    }
}
