// SPDX-License-Identifier: Apache-2.0
/**
 * TypeScript mirror of schema/label-template-1.0.schema.json.
 * The JSON Schema is the source of truth: when it changes, update these types
 * and the Java parser (smart-label-core) in the same pull request.
 */

export type Unit = 'mm' | 'in' | 'pt';
export type FieldType = 'string' | 'integer' | 'decimal' | 'boolean' | 'date' | 'list';

export interface Page {
  width: number;
  height: number;
  unit: Unit;
  dpi?: 152 | 203 | 300 | 600;
  margin?: number;
}

export interface FieldDefinition {
  type?: FieldType;
  required?: boolean;
  default?: unknown;
  format?: string;
  maxLength?: number;
  description?: string;
  sample?: unknown;
}

export interface Font {
  family?: string;
  size?: number;
  weight?: 'normal' | 'bold';
  style?: 'normal' | 'italic';
}

interface Geometry {
  id: string;
  x: number;
  y: number;
  w?: number;
  h?: number;
  rotation?: 0 | 90 | 180 | 270;
  visibleIf?: string;
}

export interface TextElement extends Geometry {
  type: 'text';
  value: string;
  font?: Font;
  align?: 'left' | 'center' | 'right';
  verticalAlign?: 'top' | 'middle' | 'bottom';
  overflow?: 'clip' | 'wrap' | 'shrink';
  maxLines?: number;
}

export interface BarcodeElement extends Geometry {
  type: 'barcode';
  symbology: 'CODE128' | 'CODE39' | 'EAN13' | 'EAN8' | 'UPCA' | 'ITF';
  value: string;
  humanReadable?: boolean;
}

export interface QrCodeElement extends Geometry {
  type: 'qrcode' | 'datamatrix';
  value: string;
  size?: number;
  ecc?: 'L' | 'M' | 'Q' | 'H';
}

export interface ImageElement extends Geometry {
  type: 'image';
  src: string;
  fit?: 'contain' | 'cover' | 'stretch';
  monochrome?: boolean;
}

export interface LineElement extends Geometry {
  type: 'line';
  thickness?: number;
}

export interface RectElement extends Geometry {
  type: 'rect';
  thickness?: number;
  fill?: 'none' | 'black';
  radius?: number;
}

export type LabelElement =
  | TextElement
  | BarcodeElement
  | QrCodeElement
  | ImageElement
  | LineElement
  | RectElement;

export interface Section {
  id: string;
  elements: LabelElement[];
}

export interface LabelTemplate {
  $schema?: string;
  schemaVersion: '1.0';
  id: string;
  name?: string;
  description?: string;
  version?: number;
  page: Page;
  fields?: Record<string, FieldDefinition>;
  sections: Section[];
}
