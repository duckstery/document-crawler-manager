package com.crawler.manager.structures;

import javax.xml.bind.annotation.*;
import java.util.ArrayList;

/**
 * Patch object
 */
@XmlRootElement
@XmlAccessorType(XmlAccessType.FIELD)
public class Patch {

    // ****************************
    // Properties
    // ****************************

    /**
     * Drive ID of patch;
     */
    private String id;
    /**
     * Patch address
     */
    private String address;
    /**
     * Release date
     */
    private String releaseDate;
    /**
     * Version
     */
    private String version;
    /**
     * Status
     */
    private String status;
    /**
     * Data hash
     */
    private String hash;
    /**
     * Flag to determine local Monolist version
     */
    private boolean isOperating;
    /**
     * Features of patch
     */
    @XmlElementWrapper(name="features")
    @XmlElement(name="feature")
    private ArrayList<String> features;
    /**
     * Adjustments in this patch
     */
    @XmlElementWrapper(name="adjustments")
    @XmlElement(name="adjustment")
    private ArrayList<String> adjustments;
    /**
     * Bug fixes in this patch
     */
    @XmlElementWrapper(name="fixes")
    @XmlElement(name="fix")
    private ArrayList<String> fixes;

    // ****************************
    // Public
    // ****************************

    public Patch() {
        version = "";
        releaseDate = "";
        status = "";
    }

    /**
     * Get Drive ID of patch
     *
     * @return
     */
    public String getId() {
        return id;
    }

    /**
     * Set Drive ID of patch
     *
     * @param id
     */
    public void setId(String id) {
        this.id = id;
    }

    /**
     * Get patch address (url)
     *
     * @return
     */
    public String getAddress() {
        return address;
    }

    /**
     * Set patch address (url)
     *
     * @param address
     */
    public void setAddress(String address) {
        this.address = address;
    }

    /**
     * Get release date
     *
     * @return
     */
    public String getReleaseDate() {
        return releaseDate;
    }

    /**
     * Set release date
     *
     * @param releaseDate
     */
    public void setReleaseDate(String releaseDate) {
        this.releaseDate = releaseDate;
    }

    /**
     * Get version
     *
     * @return
     */
    public String getVersion() {
        return version;
    }

    /**
     * Set version
     *
     * @param version
     */
    public void setVersion(String version) {
        this.version = version;
    }

    /**
     * Set is operating
     *
     * @param hash
     */
    public void checkVersion(String hash) {
        isOperating = this.hash.equals(hash);
    }

    /**
     * Get status
     *
     * @return
     */
    public String getStatus() {
        return status;
    }

    /**
     * Check if patch is not archived
     *
     * @return
     */
    public boolean isDeprecated() {
        return this.status != null && this.status.equals("deprecated");
    }

    /**
     * Set status
     *
     * @param status
     */
    public void setStatus(String status) {
        this.status = status;
    }

    /**
     * Get hash
     *
     * @return
     */
    public String getHash() {
        return hash;
    }

    /**
     * Set hash
     *
     * @param hash
     */
    public void setHash(String hash) {
        this.hash = hash;
    }

    /**
     * Get is operating
     *
     * @return
     */
    public boolean isOperating() {
        return isOperating;
    }

    /**
     * Get features
     *
     * @return
     */
    public ArrayList<String> getFeatures() {
        return features;
    }

    /**
     * Set features
     *
     * @param features
     */
    public void setFeatures(ArrayList<String> features) {
        this.features = features;
    }

    /**
     * Get adjustments
     *
     * @return
     */
    public ArrayList<String> getAdjustments() {
        return adjustments;
    }

    /**
     * Set adjustments
     *
     * @param adjustments
     */
    public void setAdjustments(ArrayList<String> adjustments) {
        this.adjustments = adjustments;
    }

    /**
     * Get fixes
     *
     * @return
     */
    public ArrayList<String> getFixes() {
        return fixes;
    }

    /**
     * Set fixes
     *
     * @param fixes
     */
    public void setFixes(ArrayList<String> fixes) {
        this.fixes = fixes;
    }

    /**
     * To string
     * @return
     */
    @Override
    public String toString() {
        return "Patch{" +
                "id='" + id + '\'' +
                ", releaseDate='" + releaseDate + '\'' +
                ", version='" + version + '\'' +
                ", status='" + status + '\'' +
                ", hash='" + hash + '\'' +
                ", isOperating=" + isOperating +
                ", features=" + features +
                ", fixes=" + fixes +
                '}';
    }
}
