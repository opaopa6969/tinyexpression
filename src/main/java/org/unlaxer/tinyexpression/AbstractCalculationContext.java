package org.unlaxer.tinyexpression;

import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;

import org.unlaxer.tinyexpression.types.RecordFields;

public abstract class AbstractCalculationContext implements CalculationContext{
	
	public final int scale;
	public final RoundingMode roundingMode;
	public final Angle angle;
	
	public final Map<String,Number> valueByName = newMap();
	
	public final Map<String,Boolean> booleanByName = newMap();
	
	public final Map<String,String> stringByName = newMap();
	
	public final Map<String,Object> objectByName = newMap();
	
	Random random = new Random();
	
	AbstractCalculationContext(int scale, RoundingMode roundingMode , Angle angle) {
		super();
		this.scale = scale;
		this.roundingMode = roundingMode;
		this.angle = angle;
	}
	
	AbstractCalculationContext() {
		this(10,RoundingMode.HALF_UP , Angle.DEGREE);
	}

	/* (non-Javadoc)
	 * @see org.unlaxer.tinyexpression.ICalculationContext#set(java.lang.String, java.lang.String)
	 */
	@Override
	public void set(String name,String value) {
		stringByName.put(name, value);
	}
	
	/* (non-Javadoc)
	 * @see org.unlaxer.tinyexpression.ICalculationContext#getString(java.lang.String)
	 */
	@Override
	public Optional<String> getString(String name){
		String value = field(name, String.class);
		return Optional.ofNullable(value == null ? stringByName.get(name) : value);
	}

	/* (non-Javadoc)
	 * @see org.unlaxer.tinyexpression.ICalculationContext#set(java.lang.String, float)
	 */
	@Override
	public void set(String name,float value) {
	  
		valueByName.put(name, value);
	}
	
	/* (non-Javadoc)
	 * @see org.unlaxer.tinyexpression.ICalculationContext#getValue(java.lang.String)
	 */
	@Override
	public Optional<Float> getValue(String name) {
		Number value = number(name);
		if (value == null) {
			return Optional.empty();
		}
		if (value instanceof Float f) {
			return Optional.of(f);
		}
		return Optional.of(value.floatValue());
	}
	
	/* (non-Javadoc)
	 * @see org.unlaxer.tinyexpression.ICalculationContext#set(java.lang.String, boolean)
	 */
	@Override
	public void set(String name , boolean value) {
		booleanByName.put(name, value);
	}
	
	/* (non-Javadoc)
	 * @see org.unlaxer.tinyexpression.ICalculationContext#getBoolean(java.lang.String)
	 */
	@Override
	public Optional<Boolean> getBoolean(String name){
		Boolean value = booleanByName.get(name);
		return Optional.ofNullable(value == null ? field(name, Boolean.class) : value);
	}
	
	
	
	@SuppressWarnings("unchecked")
	@Override
	public <T> Optional<T> getObject(String name, Class<T> clazz) {
		Object value = objectByName.get(name);
		return (Optional<T>) Optional.ofNullable(value == null ? field(name, Object.class) : value);
	}

	@Override
	public void setObject(String name, Object object) {
		objectByName.put(name, object);
	}

	/* (non-Javadoc)
	 * @see org.unlaxer.tinyexpression.ICalculationContext#isExists(java.lang.String)
	 */
	@Override
	public boolean isExists(String name) {
		return valueByName.get(name) != null ||
				booleanByName.get(name) != null ||
				stringByName.get(name) != null ||
				objectByName.get(name) != null ||
				field(name, Object.class) != null;
	}

	private Number number(String name) {
		Number value = field(name, Number.class);
		return value == null ? valueByName.get(name) : value;
	}

	/**
	 * The field a name with a path reads from a record variable (issue #292), or null. It comes before a
	 * value held under the whole name, so that what a type table checks is what a formula reads.
	 */
	private <T> T field(String name, Class<T> type) {
		Object value = RecordFields.read(name, this::given);
		return type.isInstance(value) ? type.cast(value) : null;
	}

	/** One of several types can be a string, a number or a boolean too (issue #293). */
	private Object given(String name) {
		for(Map<String, ?> values : List.of(objectByName, valueByName, stringByName, booleanByName)) {
			Object value = values.get(name);
			if(value != null) {
				return value;
			}
		}
		return null;
	}
	
	/* (non-Javadoc)
	 * @see org.unlaxer.tinyexpression.ICalculationContext#angle(double)
	 */
	@Override
	public double radianAngle(double angleValue) {
		if(angle == Angle.RADIAN){
			return angleValue;
		}
		return Math.toRadians(angleValue);
	}
	
	/* (non-Javadoc)
	 * @see org.unlaxer.tinyexpression.ICalculationContext#nextRandom()
	 */
	@Override
	public float nextRandom() {
		return random.nextFloat();
	}
	
	@Override
	public Angle angle() {
		return angle;
	}

	@Override
	public int scale() {
		return scale;
	}

	@Override
	public RoundingMode roundingMode() {
		return roundingMode;
	}

	public abstract <T> Map<String,T> newMap();

  @Override
  public void set(String name, Number value) {
    valueByName.put(name, value);
  }

  @Override
  public Optional<? extends Number> getNumber(String name) {
    return Optional.ofNullable(number(name));
  }
	
  @Override
  public boolean inDayTimeRange(
      DayOfWeek fromDayInclusive, float fromDayHourInclusive,
      DayOfWeek toDayInclusive, float toDayHourExclusive) {

    Optional<Float> nowHourOpt = getValue("nowHour");
    Optional<Float> nowDayOfWeekOpt = getValue("nowDayOfWeek");

    if (nowHourOpt.isEmpty() || nowDayOfWeekOpt.isEmpty()) {
      return false;
    }

    float nowHour = nowHourOpt.get();
    float nowDayOfWeek = nowDayOfWeekOpt.get();

    boolean spansWeek = fromDayInclusive.getValue() > toDayInclusive.getValue();

    boolean withinDayOfWeek = false;
    if (spansWeek) {
      withinDayOfWeek = (nowDayOfWeek >= fromDayInclusive.getValue())
          || (nowDayOfWeek <= toDayInclusive.getValue());
    } else {
      withinDayOfWeek = (nowDayOfWeek >= fromDayInclusive.getValue())
          && (nowDayOfWeek <= toDayInclusive.getValue());
    }

    if (! withinDayOfWeek) return false;

    boolean withinTime = false;
    if (fromDayInclusive.getValue() == toDayInclusive.getValue()) {
      boolean spansMidnight = fromDayHourInclusive > toDayHourExclusive;
      withinTime = spansMidnight
          ? (nowHour >= fromDayHourInclusive) || (nowHour < toDayHourExclusive)
          : (nowHour >= fromDayHourInclusive) && (nowHour < toDayHourExclusive);
    } else if (fromDayInclusive.getValue() == nowDayOfWeek) {
      withinTime = nowHour >= fromDayHourInclusive;
    } else if (toDayInclusive.getValue() == nowDayOfWeek) {
      withinTime = nowHour < toDayHourExclusive;
    } else {
      // If we're on any day between to from and to day then we're definitely within the time range
      withinTime = true;
    }

    return withinTime;
  }

	

}