import java.awt.Color;
import java.awt.image.BufferedImage;

/**
 * Multi-Factor Painting Accuracy Evaluator:
 * - Color Match (30%)
 * - Composition & Spatial Alignment (35%)
 * - Shapes & Contour Similarity (20%)
 * - Canvas Coverage & Detail Completion (15%)
 *
 * Produces Ranks:
 * - S: >= 90% (Masterpiece)
 * - A: >= 75% (Passable High-Tier)
 * - B: >= 60% (Suspicious)
 * - C: < 60% (Obvious Counterfeit)
 */
public final class ForgeryEvaluator {
    public static final Color BLANK_CANVAS_COLOR = new Color(245, 238, 220);

    public static final class EvaluationBreakdown {
        private final int colorScore;        // 30%
        private final int compositionScore;  // 35%
        private final int shapeScore;        // 20%
        private final int coverageScore;     // 15%
        private final int overallScore;
        private final String rank;

        public EvaluationBreakdown(int color, int composition, int shape, int coverage, int overall) {
            this.colorScore = Math.max(5, Math.min(100, color));
            this.compositionScore = Math.max(5, Math.min(100, composition));
            this.shapeScore = Math.max(5, Math.min(100, shape));
            this.coverageScore = Math.max(5, Math.min(100, coverage));
            this.overallScore = Math.max(5, Math.min(100, overall));
            if (this.overallScore >= 90) {
                this.rank = "S";
            } else if (this.overallScore >= 75) {
                this.rank = "A";
            } else if (this.overallScore >= 60) {
                this.rank = "B";
            } else {
                this.rank = "C";
            }
        }

        public EvaluationBreakdown(int color, int shape, int position, int overall) {
            this(color, position, shape, (color + position) / 2, overall);
        }

        public int getColorScore() { return colorScore; }
        public int getCompositionScore() { return compositionScore; }
        public int getPositionScore() { return compositionScore; }
        public int getShapeScore() { return shapeScore; }
        public int getCoverageScore() { return coverageScore; }
        public int getOverallScore() { return overallScore; }
        public int getScore() { return overallScore; }
        public String getRank() { return rank; }
    }

    private ForgeryEvaluator() { }

    public static EvaluationBreakdown evaluate(BufferedImage fake, BufferedImage original) {
        return evaluateBreakdown(original, fake, null);
    }

    public static int evaluateAccuracy(BufferedImage original, BufferedImage fake, Color[] palette) {
        return evaluateBreakdown(original, fake, palette).getOverallScore();
    }

    public static EvaluationBreakdown evaluateBreakdown(BufferedImage original, BufferedImage fake, Color[] palette) {
        if (original == null || fake == null) {
            return new EvaluationBreakdown(10, 10, 10, 10, 10);
        }

        int width = Math.min(original.getWidth(), fake.getWidth());
        int height = Math.min(original.getHeight(), fake.getHeight());
        if (width <= 0 || height <= 0) {
            return new EvaluationBreakdown(10, 10, 10, 10, 10);
        }

        // 1. Check blank canvas ratio & coverage
        int blankPixels = 0;
        int nonBlankFake = 0;
        int nonBlankOrig = 0;
        int totalPixels = 0;
        int blankR = BLANK_CANVAS_COLOR.getRed();
        int blankG = BLANK_CANVAS_COLOR.getGreen();
        int blankB = BLANK_CANVAS_COLOR.getBlue();

        for (int y = 0; y < height; y += 2) {
            for (int x = 0; x < width; x += 2) {
                totalPixels++;
                int fRgb = fake.getRGB(x, y);
                int fr = (fRgb >> 16) & 0xFF;
                int fg = (fRgb >> 8) & 0xFF;
                int fb = fRgb & 0xFF;
                boolean isBlank = Math.abs(fr - blankR) + Math.abs(fg - blankG) + Math.abs(fb - blankB) < 18;
                if (isBlank) {
                    blankPixels++;
                } else {
                    nonBlankFake++;
                }

                int oRgb = original.getRGB(x, y);
                int or = (oRgb >> 16) & 0xFF;
                int og = (oRgb >> 8) & 0xFF;
                int ob = oRgb & 0xFF;
                if (Math.abs(or - blankR) + Math.abs(og - blankG) + Math.abs(ob - blankB) >= 18) {
                    nonBlankOrig++;
                }
            }
        }

        double blankRatio = (double) blankPixels / Math.max(1, totalPixels);
        if (blankRatio > 0.94) {
            int base = Math.max(5, (int) Math.round((1.0 - blankRatio) * 80.0));
            return new EvaluationBreakdown(base, base, base, Math.max(5, base / 2), base);
        }

        // --- FACTOR 4: COVERAGE & DETAIL COMPLETION (15%) ---
        double coverageRatio = (double) nonBlankFake / Math.max(1, nonBlankOrig);
        int coverageScore = Math.max(10, Math.min(100, (int) Math.round(Math.min(1.0, coverageRatio * 1.05) * 100.0)));

        // --- FACTOR 1: COLOR SIMILARITY (30%) ---
        long diffR = 0, diffG = 0, diffB = 0;
        int sampleCount = 0;
        for (int y = 0; y < height; y += 2) {
            for (int x = 0; x < width; x += 2) {
                int oRgb = original.getRGB(x, y);
                int fRgb = fake.getRGB(x, y);
                diffR += Math.abs(((oRgb >> 16) & 0xFF) - ((fRgb >> 16) & 0xFF));
                diffG += Math.abs(((oRgb >> 8) & 0xFF) - ((fRgb >> 8) & 0xFF));
                diffB += Math.abs((oRgb & 0xFF) - (fRgb & 0xFF));
                sampleCount++;
            }
        }
        double avgColorDist = sampleCount > 0 ? (double) (diffR + diffG + diffB) / (sampleCount * 3.0 * 255.0) : 1.0;
        double colorMatch = Math.max(0.0, 1.0 - avgColorDist * 1.5);

        // Palette usage bonus
        int paletteMatches = 0;
        int targetColors = Math.min(6, palette == null ? 0 : palette.length);
        if (palette != null && targetColors > 0) {
            for (int i = 0; i < targetColors; i++) {
                Color c = palette[i];
                int tr = c.getRed(), tg = c.getGreen(), tb = c.getBlue();
                boolean found = false;
                for (int y = 0; y < height && !found; y += 4) {
                    for (int x = 0; x < width && !found; x += 4) {
                        int rgb = fake.getRGB(x, y);
                        if (Math.abs(((rgb >> 16) & 0xFF) - tr) + Math.abs(((rgb >> 8) & 0xFF) - tg)
                            + Math.abs((rgb & 0xFF) - tb) < 35) {
                            found = true;
                            paletteMatches++;
                        }
                    }
                }
            }
        }
        double paletteScore = targetColors > 0 ? (double) paletteMatches / targetColors : 1.0;
        int colorScore = Math.max(10, Math.min(100, (int) Math.round((colorMatch * 0.85 + paletteScore * 0.15) * 100.0)));

        // --- FACTOR 3: SHAPES & CONTOURS (20%) ---
        double edgeMatchSum = 0.0;
        int edgePoints = 0;
        for (int y = 2; y < height - 2; y += 2) {
            for (int x = 2; x < width - 2; x += 2) {
                int oLumL = getLuminance(original.getRGB(x - 1, y));
                int oLumR = getLuminance(original.getRGB(x + 1, y));
                int oLumU = getLuminance(original.getRGB(x, y - 1));
                int oLumD = getLuminance(original.getRGB(x, y + 1));
                int oGrad = Math.abs(oLumR - oLumL) + Math.abs(oLumD - oLumU);

                int fLumL = getLuminance(fake.getRGB(x - 1, y));
                int fLumR = getLuminance(fake.getRGB(x + 1, y));
                int fLumU = getLuminance(fake.getRGB(x, y - 1));
                int fLumD = getLuminance(fake.getRGB(x, y + 1));
                int fGrad = Math.abs(fLumR - fLumL) + Math.abs(fLumD - fLumU);

                double gradDiff = Math.abs(oGrad - fGrad) / 255.0;
                edgeMatchSum += Math.max(0.0, 1.0 - gradDiff * 1.4);
                edgePoints++;
            }
        }
        double avgShapeMatch = edgePoints > 0 ? edgeMatchSum / edgePoints : 0.5;
        int shapeScore = Math.max(10, Math.min(100, (int) Math.round(avgShapeMatch * 100.0)));

        // --- FACTOR 2: COMPOSITION & SPATIAL ALIGNMENT (35%) ---
        int cols = 8;
        int rows = 6;
        int blockW = width / cols;
        int blockH = height / rows;
        double blockScoreSum = 0.0;

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                int startX = c * blockW;
                int startY = r * blockH;
                int endX = (c == cols - 1) ? width : startX + blockW;
                int endY = (r == rows - 1) ? height : startY + blockH;

                long oR = 0, oG = 0, oB = 0;
                long fR = 0, fG = 0, fB = 0;
                int bCount = 0;

                for (int by = startY; by < endY; by += 2) {
                    for (int bx = startX; bx < endX; bx += 2) {
                        int orgb = original.getRGB(bx, by);
                        oR += (orgb >> 16) & 0xFF;
                        oG += (orgb >> 8) & 0xFF;
                        oB += orgb & 0xFF;

                        int frgb = fake.getRGB(bx, by);
                        fR += (frgb >> 16) & 0xFF;
                        fG += (frgb >> 8) & 0xFF;
                        fB += frgb & 0xFF;

                        bCount++;
                    }
                }

                if (bCount > 0) {
                    double d = (Math.abs((double) oR / bCount - (double) fR / bCount)
                        + Math.abs((double) oG / bCount - (double) fG / bCount)
                        + Math.abs((double) oB / bCount - (double) fB / bCount)) / (3.0 * 255.0);
                    blockScoreSum += Math.max(0.0, 1.0 - d * 1.5);
                }
            }
        }
        double avgPositionMatch = blockScoreSum / (cols * rows);
        int compositionScore = Math.max(10, Math.min(100, (int) Math.round(avgPositionMatch * 100.0)));

        // --- MULTI-FACTOR WEIGHTED FORMULA ---
        // Color (30%) + Composition (35%) + Shape (20%) + Coverage (15%)
        double weighted = colorScore * 0.30 + compositionScore * 0.35 + shapeScore * 0.20 + coverageScore * 0.15;
        int overallScore = Math.max(10, Math.min(100, (int) Math.round(weighted)));

        return new EvaluationBreakdown(colorScore, compositionScore, shapeScore, coverageScore, overallScore);
    }

    private static int getLuminance(int rgb) {
        int r = (rgb >> 16) & 0xFF;
        int g = (rgb >> 8) & 0xFF;
        int b = rgb & 0xFF;
        return (299 * r + 587 * g + 114 * b) / 1000;
    }
}
