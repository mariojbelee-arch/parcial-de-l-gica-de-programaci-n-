public class Terrestre extends Envio {

    public Terrestre(String c, String cl, double p, double d){
        super(c, cl, p, d);
    }

    public double calcularTarifa(){
        return (distancia * 1500) + (peso * 2000);
    }
}