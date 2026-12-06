/*--------------------------------------------------------------------------------------------------------------------------------------------------------------
Владельцем данного исходного кода является Удовиченко Константин Александрович, емайл:w5277c@gmail.com, по всем правовым вопросам обращайтесь на email.
----------------------------------------------------------------------------------------------------------------------------------------------------------------
15.04.2016	w5277c@gmail.com		Начало
13.05.2016	w5277c@gmail.com		Скопировано с основной библиотеки
21.05.2016	w5277c@gmail.com		Переделано для работы с потоком
31.07.2016	w5277c@gmail.com		Поддержка кодировки
27.03.2019	w5277c@gmail.com		Потоковая запись
12.08.2019	w5277c@gmail.com		Возможность вывода JSON с подстановкой имени ключа вместо идентификатора
11.10.2019	w5277c@gmail.com		ASCII(InputStream) и UTF-8(InputStreamReader) режим парсинга
06.12.2022	konstantin@5277.ru		Добавлен функционал экранирования
18.03.2024	w5277c@gmail.com		Не нужно экранировать одиночные кавычки
--------------------------------------------------------------------------------------------------------------------------------------------------------------*/
//TODO ВЫПИЛИТЬ работу с InputStream, так как не поддерживает UTF-8

package ru.pp.w5277c.json;

import java.io.IOException;
import java.io.OutputStream;
import java.io.Reader;
import java.io.StringReader;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;

public class JObject {
	public		static	final	String				TRUE				= "true";
	public		static	final	String				FALSE				= "false";
	public		static	final	char				T					= 't';
	public		static	final	char				F					= 'f';
	public		static	final	char				DELIMETER			= ':';
	public		static	final	char				OPEN_BRACKET		= '{';
	public		static	final	char				CLOSE_BRACKET		= '}';
	public		static	final	char				SQ_OPEN_BRACKET		= '[';
	public		static	final	char				SQ_CLOSE_BRACKET	= ']';
	public		static	final	char				COMMA				= ',';
	public		static	final	char				QUOT_MARK			= '\"';
	public		static	final	char				SPACE				= ' ';
	public		static	final	char				TAB					= '\t';
	public		static	final	char				NEW_LINE			= '\n';
	public		static	final	String				NULL				= "null";

	protected					LinkedList<JObject>	jItems				= new LinkedList<JObject>();
	protected					Map<String, JObject>indexes				= new HashMap<String, JObject>();
	protected					String				id					= null;
	protected					String				value;

	private						long				parseTime			= 0;

	private		static			EscapeInterface		ei					= new EscapeInterface() {
		@Override
		public char escape(char _c) {
			switch(_c) {
				case '\t':
					return 't';
				case '\b':
					return 'b';
				case '\n':
					return 'n';
				case '\r':
					return 'r';
				case '\f':
					return 'f';
//				case '\'':
//					return '\'';
				case '\"':
					return '\"';
				case '\\':
					return '\\';
			}
			return 0x00;
		}

		@Override
		public char unescape(char _c) {
			switch(_c) {
				case 't':
					return '\t';
				case 'b':
					return '\b';
				case 'n':
					return '\n';
				case 'r':
					return '\r';
				case 'f':
					return '\f';
//				case '\'':
//					return '\'';
				case '\"':
					return '\"';
				case '\\':
					return '\\';
			}
			return _c;
		}
	};
			  
	
	public JObject() {
	}

	public JObject(String _id) {
		this.id = _id;
	}

	public static Reader str2reader(String _str) {
		return new StringReader(_str);
	}
	public static Reader part2reader(Reader _reader, int _length) throws IOException {
		char[] buffer = new char[_length];
		_reader.read(buffer, 0, _length);
		return new StringReader(new String(buffer));
	}

	public JObject(Reader _reader) throws Exception {
		char c = skip(_reader, SPACE, TAB, '\r', '\n');
		if(OPEN_BRACKET != c) {
			throw new ParseException("Missing open bracket, got:" + Short2Hex(c) + ":'" + c + "'");
		}
		long tmp = System.currentTimeMillis();
		parse(_reader);
		parseTime = System.currentTimeMillis() - tmp;
	}

	public JObject add(JObject ..._jObjects) {
		for(JObject jObj : _jObjects) {
			jItems.add(jObj);
			if(null != jObj.getId()) {
				indexes.put(jObj.getId(), jObj);
			}
		}
		return this;
	}
	
	public JObject add(String _id, Object _value) throws Exception {
		if(_value instanceof String) {
			return add(new JString(_id, (String)_value));
		}
		if(	_value instanceof Byte || _value instanceof Short || _value instanceof Integer || _value instanceof Long || _value instanceof Float ||
			_value instanceof Double) {
			
			return add(new JNumber(_id, _value));
		}
		if( _value instanceof Boolean) {
			return add(new JBoolean(_id, (Boolean)_value));
		}
		throw new Exception("Unsuported value type for:" + _id);
	}

	protected void parse(Reader _reader) throws Exception {
		while(true) {
			char c = skip(_reader, SPACE, TAB, '\r', '\n');
			String subObjectId = null;
			if(QUOT_MARK == c) {
				StringBuilder sb = new StringBuilder();
				readStr(_reader, sb);
				subObjectId = sb.toString();
				c = skip(_reader, SPACE, TAB, '\r', '\n');
				if(DELIMETER != c) {
					throw new ParseException("Missing delimeter");
				}
				c = skip(_reader, SPACE, TAB, '\r', '\n');
			}

			JObject jobj = null;
			switch(c) {
				case CLOSE_BRACKET:
				case SQ_CLOSE_BRACKET:
					break;
				case OPEN_BRACKET:
					jobj = new JObject(subObjectId);
					((JObject)jobj).parse(_reader);
					c = (char)_reader.read();
					if(65535 == c) {
						throw new UnexpectedEndException();
					}
					break;
				case SQ_OPEN_BRACKET:
					jobj = new JArray(subObjectId);
					((JArray)jobj).parse(_reader);
					c = (char)_reader.read();
					if(65535 == c) {
						throw new UnexpectedEndException();
					}
					break;
				case QUOT_MARK:
					jobj = new JString(subObjectId);
					((JString)jobj).parse(_reader);
					c = (char)_reader.read();
					if(65535 == c) {
						throw new UnexpectedEndException();
					}
					break;
				case T:
				case F:
					jobj = new JBoolean(subObjectId);
					c = ((JBoolean)jobj).parse(_reader, c);
					break;
				default:
					jobj = new JNumber(subObjectId);
					c = ((JNumber)jobj).parse(_reader, c);
					break;
			}
			if(null != jobj) {
				jItems.add(jobj);
				if(null != jobj.getId()) {
					indexes.put(jobj.getId(), jobj);
				}
			}

			if(c == SPACE || c == TAB || c == '\r' || c == '\n') {
				c = skip(_reader, SPACE, TAB, '\r', '\n');
			}

			if(this instanceof JArray && SQ_CLOSE_BRACKET == c) {
				break;
			}
			if(this instanceof JObject && CLOSE_BRACKET == c) {
				break;
			}
			if(COMMA != c) {
				throw new ParseException("Expected comma, got:" + c);
			}
		}
	}

	public String getId() {
		return id;
	}
	public void setId(String _id) {
		this.id = _id;
	}

	public String getValue() {
		return value;
	}
	public void setValue(String _value) throws Exception {
		this.value = _value;
	}

	public boolean contains(String _id) {
		return indexes.containsKey(_id);
	}

	public JObject get(String _id) throws MissingFieldException {
		JObject obj = indexes.get(_id);
		if(null == obj) {
			throw new MissingFieldException(_id);
		}
		return obj;
	}

	public Long getLong(String _id) throws MissingFieldException {
		JObject obj = get(_id);
		return NULL.equals(obj.getValue()) ? null : Long.valueOf(obj.getValue());
	}
	public Integer getInt(String _id) throws MissingFieldException {
		JObject obj = get(_id);
		return NULL.equals(obj.getValue()) ? null : Integer.valueOf(obj.getValue());
	}
	public Double getDouble(String _id) throws MissingFieldException {
		JObject obj = get(_id);
		return NULL.equals(obj.getValue()) ? null : Double.valueOf(obj.getValue());
	}
	public Float getFloat(String _id) throws MissingFieldException {
		JObject obj = get(_id);
		return NULL.equals(obj.getValue()) ? null : Float.valueOf(obj.getValue());
	}
	public Byte getByte(String _id) throws MissingFieldException {
		JObject obj = get(_id);
		return NULL.equals(obj.getValue()) ? null : Byte.valueOf(obj.getValue());
	}
	public Boolean getBoolean(String _id) throws MissingFieldException {
		JObject obj = get(_id);
		if(obj.getValue().equalsIgnoreCase(TRUE)) {
			return true;
		}
		else if (obj.getValue().equalsIgnoreCase(FALSE)) {
			return false;
		}
		return null;
	}
	public String getString(String _id) throws MissingFieldException {
		JObject obj = get(_id);
		return obj.getValue();
	}
	public byte[] getBytes(String _id) throws MissingFieldException {
		JObject obj = get(_id);
		return (null == obj.getValue() || NULL.equals(obj.getValue()) || obj.getValue().isEmpty()) ? null : Utils.parseHexBinary(obj.getValue());
	}
	public byte[] getBase64(String _id) throws MissingFieldException {
		JObject obj = get(_id);
		return (null == obj.getValue() || NULL.equals(obj.getValue()) || obj.getValue().isEmpty()) ? null : Utils.parseBase64Binary(obj.getValue());
	}

	public LinkedList<JObject> getItems() {
		return jItems;
	}

	char skip(Reader _reader, char... _chars) throws Exception {
		int tmp;
		while((tmp = _reader.read()) != -1) {
			char _c = (char)tmp;
			boolean exist = false;
			for(char c : _chars) {
				if(c == _c) {
					exist = true;
					break;
				}
			}
			if(!exist) {
				return _c;
			}
		}
		throw new UnexpectedEndException();
	}

	protected char read(Reader _reader, StringBuilder _sb, char... _stopChs) throws Exception {
		int tmp;
		while((tmp = _reader.read()) != -1) {
			char c = (char)tmp;
			for(char stopCh : _stopChs) {
				if(stopCh == c) {
					return c;
				}
			}
			_sb.append(c);
		}
		throw new UnexpectedEndException();
	}

	protected char readStr(Reader _reader, StringBuilder _sb) throws Exception {
		char lastCh = 0x00;
		int tmp;
		while((tmp = _reader.read()) != -1) {
			char c = (char)tmp;
			if(null != ei) {
				if('\\' == lastCh) {
					if('u' == c) {
						c = (char)Long.parseLong("" + (char)_reader.read() + (char)_reader.read() + (char)_reader.read() + (char)_reader.read(), 0x10);
					}
					else {
						c = ei.unescape(c);
					}
					lastCh = 0x00;
					_sb.append(c);
					continue;
				}
				else if('\\' == c) {
					lastCh = c;
					continue;
				}
			}				
			if(QUOT_MARK == c) {
				return c;
			}
			lastCh = c;
			_sb.append(c);
		}
		throw new UnexpectedEndException();
	}

	public static String Short2Hex(int _val) {
		final String result = Integer.toHexString(_val & 0x0000ffff);
		return "0000".substring(0x00, 0x04 - result.length()) + result;
	}

	public String toString(String _value) {
		return (null == id ? _value : QUOT_MARK + escape(id) + QUOT_MARK + DELIMETER + _value);
	}

	void writePrefix(OutputStream _os) throws IOException {
		if(null!=id) {
			_os.write((QUOT_MARK + escape(id) + QUOT_MARK + DELIMETER).getBytes("UTF-8"));
		}
	}
	void writePostfix(OutputStream _os) throws IOException {
	}

	public void write(OutputStream _os) throws IOException {
		if(null!=value || this instanceof JNull) {
			writePrefix(_os);
			_os.write(escape(value).getBytes("UTF-8"));
			writePostfix(_os);
		}
		else {
			if(null != id) {
				_os.write((QUOT_MARK + escape(id) + QUOT_MARK + DELIMETER).getBytes("UTF-8"));
			}
			_os.write(OPEN_BRACKET);
			if(!jItems.isEmpty()) {
				for(JObject jobj : jItems) {
					jobj.write(_os);
					if(jItems.getLast() != jobj) {
						_os.write(COMMA);
					}
				}
			}
			_os.write(CLOSE_BRACKET);
		}
	}

	protected String escape(String _str) {
		if(null == ei || null == _str) {
			return _str;
		}
		
		StringBuilder sb = new StringBuilder();
		for(int pos=0; pos < _str.length(); pos++) {
			char ch = _str.charAt(pos);
			char ech = ei.escape(ch);
			if(0x00 == ech) {
				sb.append(ch);
			}
			else {
				sb.append("\\").append(ech);
			}
		}
		return sb.toString();
	}

	@Override
	public String toString() {
		if(null!=value || this instanceof JNull) {
			return toString(value);
		}
		else {
			StringBuilder sb = new StringBuilder(null == id ? "" : QUOT_MARK + escape(id) + QUOT_MARK + "" + DELIMETER);
			sb.append(OPEN_BRACKET);
			if(!jItems.isEmpty()) {
				for(JObject jobj : jItems) {
					sb.append(jobj.toString());
					sb.append(COMMA);
				}
				sb.deleteCharAt(sb.length() - 0x01);
			}
			sb.append(CLOSE_BRACKET);
			return sb.toString();
		}
	}

	public long getParseTime() {
		return parseTime;
	}

	public static void setEI(EscapeInterface _ei) {
		ei = _ei;
	}
}
