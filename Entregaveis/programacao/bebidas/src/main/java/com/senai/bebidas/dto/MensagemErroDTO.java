package com.senai.bebidas.dto;

public class MensagemErroDTO {

    private Integer status;
    private String mensagem;
    private String timestamp;

    public MensagemErroDTO() {
    }

    public MensagemErroDTO(Integer status, String mensagem, String timestamp) {
        this.status = status;
        this.mensagem = mensagem;
        this.timestamp = timestamp;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getMensagem() {
        return mensagem;
    }

    public void setMensagem(String mensagem) {
        this.mensagem = mensagem;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }
}
