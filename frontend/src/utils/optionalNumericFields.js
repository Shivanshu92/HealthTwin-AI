export const buildOptionalNumericFields = (fields) => {
  const parsedFields = {};

  for (const [name, rawValue] of Object.entries(fields)) {
    if (rawValue.trim() === '') continue;

    const value = Number(rawValue);
    if (!Number.isFinite(value)) {
      throw new TypeError(`${name} must be a finite number.`);
    }

    parsedFields[name] = value;
  }

  return parsedFields;
};
