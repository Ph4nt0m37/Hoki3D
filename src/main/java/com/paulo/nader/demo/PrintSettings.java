package com.paulo.nader.demo;

import com.fasterxml.jackson.annotation.JsonGetter;

public class PrintSettings {
    private int infillPercentage;
    private boolean useRaft;
    private boolean useSupports;
    
    public PrintSettings(int infillPercentage, boolean useRaft, boolean useSupports) {
        this.infillPercentage = infillPercentage;
        this.useRaft = useRaft;
        this.useSupports = useSupports;
    }

    public int getInfillPercentage() {
        return infillPercentage;
    }

    public void setInfillPercentage(int infillPercentage) {
        this.infillPercentage = infillPercentage;
    }

    @JsonGetter("useRaft")
    public boolean useRaft() {
        return useRaft;
    }

    public void setUseRaft(boolean useRaft) {
        this.useRaft = useRaft;
    }

    @JsonGetter("useSupports")
    public boolean useSupports() {
        return useSupports;
    }

    public void setUseSupports(boolean useSupports) {
        this.useSupports = useSupports;
    }

    @Override
    public String toString() {
        return "PrintSettings [infillPercentage=" + infillPercentage + ", useRaft=" + useRaft + ", useSupports="
                + useSupports + "]";
    }
}
