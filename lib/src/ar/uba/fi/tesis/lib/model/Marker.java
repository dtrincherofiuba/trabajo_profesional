package ar.uba.fi.tesis.lib.model;


/**
 * Marker representa a un marcador.
 * Sus atributos son: 
 *  - Id
 *  - Coordenada x e y
 * 	- Radio
 * 	- Siguiente coordenada x e y
 */
public class Marker {
	private Integer id = -1;
	private MarkerName name = MarkerName.SIN_DEFINIR;
	private Long x;
	private Long y;
	private Long radius;
	private Double nextX;
	private Double nextY;
	private Boolean emulated = false;
	private Double speedX = 0d;
	private Double speedY = 0d;
	private Double accelerationX = 0d;
	private Double accelerationY = 0d;

	public Marker() {
	}

	public Marker(MarkerName name, Long x, Long y) {
		this.setName(name);
		this.x = x;
		this.y = y;
 	}

	/**
	 * Nombre del marcador
	 * @return
	 */
	public MarkerName getName() {
		return name;
	}

	/**
	 * Setea Nombre del marcador
	 * @return
	 */
	public void setName(MarkerName name) {
		this.name = name;
		this.id  = name.ordinal();
	}


	/** 
	 * Devuelve el ID de un Marcador
	 * @return Integer
	 */
	public Integer getId() {
		return id;
	}
	
	/** 
	 * Setea el ID de un Marcador
	 * @param id
	 */
	public void setId(Integer id) {
		this.id = id;
		this.name = MarkerName.values()[id];
	}
	
	/** 
	 * Devuelve la coordenada X de la posición actual del marcador
	 * @return Long
	 */
	public Long getX() {
		return x;
	}
	
	/** 
	 * Setea la coordenada X
	 * @param x
	 */
	public void setX(Long x) {
		this.x = x;
	}
	
	/** 
	 * Devuelve la coordenada Y de la posición actual del marcador
	 * @return Long
	 */
	public Long getY() {
		return y;
	}
	
	/** 
	 * Seta la coordenada Y
	 * @param y
	 */
	public void setY(Long y) {
		this.y = y;
	}
	
	/** 
	 * Devuelve el radio del marcador
	 * @return Long
	 */
	public Long getRadius() {
		return radius;
	}
	
	/** 
	 * Setea el radio de un marcador
	 * @param radius
	 */
	public void setRadius(Long radius) {
		this.radius = radius;
	}

	
	/** 
	 * Devuelve la coordenada X de la siguiente posición del marcador
	 * @return Double
	 */
	public Double getNextX() {
		return nextX;
	}

	
	/** 
	 * Setea la coordenada X de la siguiente posición del marcador
	 * @param nextX
	 */
	public void setNextX(Double nextX) {
		this.nextX = nextX;
	}

	
	/** 
	 * Devuelve la coordenada Y de la siguiente posición del marcador
	 * @return Double
	 */
	public Double getNextY() {
		return nextY;
	}

	
	/** 
	 * Setea la coordenada Y de la siguiente posición del marcador
	 * @param nextY
	 */
	public void setNextY(Double nextY) {
		this.nextY = nextY;
	}

	public void setEmulated(Boolean emulated) {
		this.emulated = emulated;
	}

	public Boolean getEmulated() {
		return this.emulated;
	}

	public Double getSpeedX() {
		return this.speedX;
	}

	public void setSpeedX(Double speedX) {
		this.speedX = speedX;
	}

	public Double getSpeedY() {
		return this.speedY;
	}

	public void setSpeedY(Double speedY) {
		this.speedY = speedY;
	}

	public Double getAccelerationX() {
		return this.accelerationX;
	}

	public void setAccelerationX(Double accelerationX) {
		this.accelerationX = accelerationX;
	}

	public Double getAccelerationY() {
		return this.accelerationY;
	}

	public void setAccelerationY(Double accelerationY) {
		this.accelerationY = accelerationY;
	}


	public String toString() {
		return "X:" + x.toString() + ";" + "Y:" + y.toString();
	}

	public enum MarkerName
	{
		SIN_DEFINIR,
		IGNORAR,
		HOMBRO_IZQUIERDO, 
		HOMBRO_DERECHO,
		CODO_IZQUIERDO, 
		CODO_DERECHO, 
		MUÑECA_IZQUIERDA,
		MUÑECA_DERECHA,
		PELVIS_LADO_IZQUIERDO,
		PELVIS_LADO_DERECHO,
		ROTULA_IZQUIERDA,
		ROTULA_DERECHA,
		TOBILLO_IZQUIERDO,
		TOBILLO_DERECHO,
		TALON_IZQUIERDO,
		TALON_DERECHO,
		EMPEINE_IZQUIERDO,
		EMPEINE_DERECHO;
		
		public static MarkerName getIdFromName(String name) {
			for (MarkerName marker : MarkerName.values()) {
		        String markerStrLower = marker.toString().toLowerCase();  
				if (name.equals( markerStrLower ) ) {
		             return marker;
		         }
		     }
		     // throw an IllegalArgumentException or return null
		     throw new IllegalArgumentException("the given name doesn't match any Marker.");
		}
	}

}
