import com.aof.mysticalbees.species.SpeciesData;

import java.nio.file.Files;
import java.nio.file.Path;

/** Plain-Java tests for the species data format (mysticalbees-mod/src/com/aof/mysticalbees/species). Run: run_species.sh */
public class SpeciesDataTest {
    static int fails, passes;
    static void ok(String name, boolean cond, Object detail) {
        if (cond) passes++; else fails++;
        System.out.println((cond ? "PASS " : "FAIL ") + name + (cond ? "" : "  " + detail));
    }
    static String err(String id, String json) {
        try { SpeciesData.parse(id, json); return null; } catch (IllegalArgumentException e) { return e.getMessage(); }
    }

    public static void main(String[] args) throws Exception {
        String meadow = Files.readString(Path.of(args[0]));
        SpeciesData d = SpeciesData.parse("mysticalbees:meadow_bee", meadow);
        ok("parses the Meadow Bee: mild climate, any flower, tends crops within 6 blocks",
                d.climate() == SpeciesData.Climate.MILD && d.flowerTag().equals("minecraft:flowers")
                        && d.tendsCrops() && d.tendRadius() == 6 && d.id().equals("mysticalbees:meadow_bee"), d);

        String bad = err("x:y", "{\"climate\":\"warm\",\"flower\":\"minecraft:flowers\"}");
        ok("an unknown climate is refused and the message names the climate field", bad != null && bad.contains("climate"), bad);

        String numJob = err("x:y", "{\"climate\":\"cold\",\"flower\":\"minecraft:flowers\",\"job\":5}");
        ok("a job that isn't a name is refused, not ignored", numJob != null && numJob.contains("job"), numJob);

        String noFlower = err("x:y", "{\"climate\":\"cold\"}");
        ok("a species with no flower is refused and the message names the flower field", noFlower != null && noFlower.contains("flower"), noFlower);

        SpeciesData plain = SpeciesData.parse("x:y", "{\"climate\":\"hot\",\"flower\":\"minecraft:wither_rose\",\"primary_color\":\"#ff8800\"}");
        ok("genes default to an empty map and crop tending to off", plain.startingGenes().isEmpty() && !plain.tendsCrops() && plain.tendRadius() == 0, plain);
        ok("a #rrggbb colour is read as a number", plain.primaryColor() == 0xff8800, plain.primaryColor());

        String badGene = err("x:y", "{\"climate\":\"mild\",\"flower\":\"minecraft:flowers\",\"genes\":{\"speed\":1}}");
        ok("an unknown gene name is refused (Productive Bees has five)", badGene != null && badGene.contains("speed"), badGene);

        String highGene = err("x:y", "{\"climate\":\"mild\",\"flower\":\"minecraft:flowers\",\"genes\":{\"endurance\":4}}");
        ok("a gene value Productive Bees doesn't have (endurance 4) is refused", highGene != null && highGene.contains("endurance"), highGene);

        String hashFlower = err("x:y", "{\"climate\":\"mild\",\"flower\":\"#minecraft:flowers\"}");
        ok("a flower written with # (or not as namespace:path) is refused", hashFlower != null && hashFlower.contains("flower"), hashFlower);

        String farRadius = err("x:y", "{\"climate\":\"mild\",\"flower\":\"minecraft:flowers\",\"tends_crops\":true,\"tend_radius\":40}");
        ok("a tending radius above 32 is refused", farRadius != null && farRadius.contains("tend_radius"), farRadius);

        ok("the Meadow file names its job: tend_crops", "tend_crops".equals(d.job()), d.job());

        SpeciesData frost = SpeciesData.parse("x:frost", "{\"climate\":\"cold\",\"flower\":\"mysticalbees:frost_bloom_flowers\","
                + "\"flower_blocks\":[\"minecraft:ice\",\"minecraft:snow_block\"],\"job\":\"powder_snow\",\"comb\":\"mysticalbees:frost_comb\"}");
        ok("parses a job name, extra flower blocks and the comb", "powder_snow".equals(frost.job())
                && frost.flowerBlocks().equals(java.util.List.of("minecraft:ice", "minecraft:snow_block"))
                && "mysticalbees:frost_comb".equals(frost.comb()), frost);

        String badJob = err("x:y", "{\"climate\":\"mild\",\"flower\":\"minecraft:flowers\",\"job\":\"dance\"}");
        ok("an unknown job is refused and the message names the job field", badJob != null && badJob.contains("job"), badJob);

        String badBlock = err("x:y", "{\"climate\":\"mild\",\"flower\":\"minecraft:flowers\",\"flower_blocks\":[\"Ice\"]}");
        ok("a flower block that isn't a block id is refused", badBlock != null && badBlock.contains("flower_blocks"), badBlock);

        System.out.println(passes + "/" + (passes + fails) + " passed");
        if (fails > 0) System.exit(1);
    }
}
