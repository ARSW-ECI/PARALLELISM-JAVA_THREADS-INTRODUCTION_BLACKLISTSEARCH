package edu.eci.arsw.blacklistvalidator;

import edu.eci.arsw.spamkeywordsdatasource.HostBlacklistsDataSourceFacade;
import edu.eci.arsw.threads.SearchInBlackListThread;

import java.util.LinkedList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class HostBlackListsValidator {

    private static final int BLACK_LIST_ALARM_COUNT = 5;

    public List<Integer> checkHost(String ipaddress) throws InterruptedException {
        return checkHost(ipaddress, 1);
    }

    public List<Integer> checkHost(String ipaddress, int N) throws InterruptedException {

        LinkedList<Integer> blackListOccurrences = new LinkedList<>();

        HostBlacklistsDataSourceFacade skds =
                HostBlacklistsDataSourceFacade.getInstance();

        int totalServers = skds.getRegisteredServersCount();
        if (N <= 0) {
            throw new IllegalArgumentException("The number of threads must be greater than zero");
        }
        if (totalServers == 0) {
            return blackListOccurrences;
        }

        int threadCount = Math.min(N, totalServers);
        int blockSize = totalServers / threadCount;
        int remainder = totalServers % threadCount;

        SearchInBlackListThread[] threads =
                new SearchInBlackListThread[threadCount];

        int start = 0;

        for (int i = 0; i < threadCount; i++) {

            int segmentSize = blockSize + (i < remainder ? 1 : 0);
            int end = start + segmentSize;

            threads[i] = new SearchInBlackListThread(
                    start,
                    end,
                    ipaddress,
                    skds
            );

            threads[i].start();

            start = end;
        }

        int checkedLists = 0;
        int occurrences = 0;

        for (SearchInBlackListThread thread : threads) {

            thread.join();

            checkedLists += thread.getCheckedServers();

            occurrences += thread.getApparitions();

            blackListOccurrences.addAll(thread.getBlackLists());
        }

        if (occurrences >= BLACK_LIST_ALARM_COUNT) {
            skds.reportAsNotTrustworthy(ipaddress);
        } else {
            skds.reportAsTrustworthy(ipaddress);
        }

        LOG.log(Level.INFO,
                "Checked Black Lists:{0} of {1}",
                new Object[]{checkedLists, totalServers});

        return blackListOccurrences;
    }

    private static final Logger LOG =
            Logger.getLogger(HostBlackListsValidator.class.getName());

}
