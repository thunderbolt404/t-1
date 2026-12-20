
package report;

import core.DTNHost;
import core.SimScenario;
import routing.CCNRouter;

/**
 * Reports network-wide CCN processing energy consumption.
 * Energy is calculated from the configured cost of each operation.
 */
public class CCNEnergyReport extends Report {

    private long staticCacheLookup;
    private long staticCacheInitWrite;

    private long oppCacheLookup;
    private long oppCacheWrite;

    private long pitLookup;
    private long pitInsert;
    private long pitUpdate;
    private long pitRemove;

    private double staticCacheLookupEnergy;
    private double staticCacheInitWriteEnergy;

    private double oppCacheLookupEnergy;
    private double oppCacheWriteEnergy;

    private double pitLookupEnergy;
    private double pitInsertEnergy;
    private double pitUpdateEnergy;
    private double pitRemoveEnergy;

    private double routerReportedEnergy;

    private void aggregateEnergy() {
        for (DTNHost host : SimScenario.getInstance()
                .getWorld().getHosts()) {

            if (!(host.getRouter() instanceof CCNRouter)) {
                continue;
            }

            CCNRouter router = (CCNRouter) host.getRouter();

            long count;

            count = router.getStaticCacheLookupCount();
            staticCacheLookup += count;
            staticCacheLookupEnergy += count
                    * router.getStaticCacheLookupEnergyCost();

            count = router.getStaticCacheInitWriteCount();
            staticCacheInitWrite += count;
            staticCacheInitWriteEnergy += count
                    * router.getStaticCacheInitWriteEnergyCost();

            count = router.getOppCacheLookupCount();
            oppCacheLookup += count;
            oppCacheLookupEnergy += count
                    * router.getOppCacheLookupEnergyCost();

            count = router.getOppCacheWriteCount();
            oppCacheWrite += count;
            oppCacheWriteEnergy += count
                    * router.getOppCacheWriteEnergyCost();

            count = router.getPitLookupCount();
            pitLookup += count;
            pitLookupEnergy += count
                    * router.getPitLookupEnergyCost();

            count = router.getPitInsertCount();
            pitInsert += count;
            pitInsertEnergy += count
                    * router.getPitInsertEnergyCost();

            count = router.getPitUpdateCount();
            pitUpdate += count;
            pitUpdateEnergy += count
                    * router.getPitUpdateEnergyCost();

            count = router.getPitRemoveCount();
            pitRemove += count;
            pitRemoveEnergy += count
                    * router.getPitRemoveEnergyCost();

            routerReportedEnergy += router.getCcnProcessingEnergy();
        }
    }

    @Override
    public void done() {
        aggregateEnergy();

        double calculatedTotalEnergy =
                staticCacheLookupEnergy
                + staticCacheInitWriteEnergy
                + oppCacheLookupEnergy
                + oppCacheWriteEnergy
                + pitLookupEnergy
                + pitInsertEnergy
                + pitUpdateEnergy
                + pitRemoveEnergy;

        write("CCN energy report for scenario " + getScenarioName()
                + "\nsim_time: " + format(getSimTime()));

        StringBuilder stats = new StringBuilder();

        stats.append("\n--- Static Cache ---");
        stats.append("\nstatic_cache_lookup_count: ")
                .append(staticCacheLookup);
        stats.append("\nstatic_cache_lookup_energy: ")
                .append(format(staticCacheLookupEnergy));
        stats.append("\nstatic_cache_init_write_count: ")
                .append(staticCacheInitWrite);
        stats.append("\nstatic_cache_init_write_energy: ")
                .append(format(staticCacheInitWriteEnergy));

        stats.append("\n--- Opportunistic Cache ---");
        stats.append("\noppo_cache_lookup_count: ")
                .append(oppCacheLookup);
        stats.append("\noppo_cache_lookup_energy: ")
                .append(format(oppCacheLookupEnergy));
        stats.append("\noppo_cache_write_count: ")
                .append(oppCacheWrite);
        stats.append("\noppo_cache_write_energy: ")
                .append(format(oppCacheWriteEnergy));

        stats.append("\n--- PIT ---");
        stats.append("\npit_lookup_count: ").append(pitLookup);
        stats.append("\npit_lookup_energy: ")
                .append(format(pitLookupEnergy));
        stats.append("\npit_insert_count: ").append(pitInsert);
        stats.append("\npit_insert_energy: ")
                .append(format(pitInsertEnergy));
        stats.append("\npit_update_count: ").append(pitUpdate);
        stats.append("\npit_update_energy: ")
                .append(format(pitUpdateEnergy));
        stats.append("\npit_remove_count: ").append(pitRemove);
        stats.append("\npit_remove_energy: ")
                .append(format(pitRemoveEnergy));

        stats.append("\n--- Total ---");
        stats.append("\ncalculated_ccn_processing_energy: ")
                .append(format(calculatedTotalEnergy));
        stats.append("\nrouter_recorded_ccn_processing_energy: ")
                .append(format(routerReportedEnergy));
        stats.append("\nenergy_validation_difference: ")
                .append(format(routerReportedEnergy
                        - calculatedTotalEnergy));

        write(stats.toString());
        super.done();
    }
}
