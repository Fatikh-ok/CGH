package kz.cardgamehub.dto;

public class GameDTO {
    private Integer id;
    private String code;
    private String name;
    private String description;
    private Boolean enabled;

    public GameDTO(Integer id,String code, String name, String description,Boolean enabled){
        this.id = id;
        this.code = code;
        this.name = name;
        this.description = description;
        this.enabled = enabled;
    }

    public Integer getId(){ return id; }
    public String getCode() { return code; }
    public String getName(){
        return name;
    }
    public String getDescription(){
        return description;
    }
    public Boolean getEnabled(){
        return enabled;
    }
}
